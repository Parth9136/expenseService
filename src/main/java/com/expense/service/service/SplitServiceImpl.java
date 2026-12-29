package com.expense.service.service;

import com.expense.service.dto.*;
import com.expense.service.entity.SplitBill;
import com.expense.service.entity.SplitParticipant;
import com.expense.service.repository.SplitBillRepository;
import com.expense.service.repository.SplitParticipantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SplitServiceImpl implements SplitService {

    private static final Logger log = LoggerFactory.getLogger(SplitServiceImpl.class);
    private static final Set<String> STOP_WORDS = Set.of(
            "upi", "neft", "imps", "rtgs", "from", "received", "payment", "pay", "bank", "transfer",
            "credit", "credited", "ref", "p2a", "p2m", "and", "the", "ltd", "limited", "pvt", "india"
    );

    private final SplitBillRepository billRepository;
    private final SplitParticipantRepository participantRepository;

    public SplitServiceImpl(SplitBillRepository billRepository, SplitParticipantRepository participantRepository) {
        this.billRepository = billRepository;
        this.participantRepository = participantRepository;
    }

    @Override
    @Transactional
    public SplitBillDto createSplit(CreateSplitRequestDto request) {
        if (request.getUserId() == null || request.getUserId().isBlank()) {
            throw new IllegalArgumentException("user_id is required");
        }
        if (request.getTotalAmount() == null || request.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException("total_amount must be greater than 0");
        }
        if (request.getParticipants() == null || request.getParticipants().isEmpty()) {
            throw new IllegalArgumentException("At least one friend/participant is required");
        }

        LocalDate billDate = LocalDate.now();
        if (request.getBillDate() != null && !request.getBillDate().isBlank()) {
            try {
                billDate = LocalDate.parse(request.getBillDate().substring(0, 10));
            } catch (DateTimeParseException ignored) {
            }
        }
        int dueDays = request.getDueDays() != null && request.getDueDays() >= 0 ? request.getDueDays() : 7;
        LocalDate dueDate = billDate.plusDays(dueDays);

        SplitBill bill = SplitBill.builder()
                .userId(request.getUserId())
                .ownerName(request.getOwnerName() != null && !request.getOwnerName().isBlank() ? request.getOwnerName() : "your friend")
                .title(request.getTitle().trim())
                .totalAmount(request.getTotalAmount())
                .billDate(billDate)
                .dueDays(dueDays)
                .build();
        SplitBill savedBill = billRepository.save(bill);

        boolean splitWithSelf = request.getSplitWithSelf() == null || request.getSplitWithSelf();
        boolean anyShareMissing = request.getParticipants().stream().anyMatch(p -> p.getShareAmount() == null);
        int divisor = request.getParticipants().size() + (splitWithSelf ? 1 : 0);
        BigDecimal equalShare = request.getTotalAmount()
                .divide(BigDecimal.valueOf(Math.max(1, divisor)), 2, RoundingMode.HALF_UP);

        List<SplitParticipant> participants = new ArrayList<>();
        for (ParticipantInputDto input : request.getParticipants()) {
            if (input.getFriendName() == null || input.getFriendName().isBlank()) {
                throw new IllegalArgumentException("Every participant needs a name");
            }
            BigDecimal share = input.getShareAmount() != null ? input.getShareAmount() : (anyShareMissing ? equalShare : BigDecimal.ZERO);
            participants.add(SplitParticipant.builder()
                    .billId(savedBill.getId())
                    .userId(savedBill.getUserId())
                    .friendName(input.getFriendName().trim())
                    .friendPhone(cleanPhone(input.getFriendPhone()))
                    .shareAmount(share)
                    .paidAmount(BigDecimal.ZERO)
                    .status("PENDING")
                    .dueDate(dueDate)
                    .reminderCount(0)
                    .build());
        }
        List<SplitParticipant> savedParticipants = participantRepository.saveAll(participants);

        List<SplitParticipantDto> dtos = savedParticipants.stream()
                .map(p -> mapParticipant(p, savedBill))
                .collect(Collectors.toList());
        return mapBill(savedBill, dtos);
    }

    @Override
    public List<SplitBillDto> getSplits(String userId) {
        List<SplitBill> bills = billRepository.findByUserIdOrderByIdDesc(userId);
        List<SplitParticipant> allParticipants = participantRepository.findByUserIdOrderByIdDesc(userId);
        Map<Long, List<SplitParticipant>> byBill = allParticipants.stream()
                .collect(Collectors.groupingBy(SplitParticipant::getBillId));

        return bills.stream().map(bill -> {
            List<SplitParticipantDto> dtos = byBill.getOrDefault(bill.getId(), Collections.emptyList())
                    .stream()
                    .map(p -> mapParticipant(p, bill))
                    .collect(Collectors.toList());
            return mapBill(bill, dtos);
        }).collect(Collectors.toList());
    }

    @Override
    public List<SplitParticipantDto> getDueReminders(String userId) {
        LocalDate today = LocalDate.now();
        Map<Long, SplitBill> billMap = billRepository.findByUserIdOrderByIdDesc(userId)
                .stream().collect(Collectors.toMap(SplitBill::getId, b -> b));

        return participantRepository.findByUserIdOrderByIdDesc(userId).stream()
                .filter(p -> !isFullyPaid(p))
                .filter(p -> p.getDueDate() != null && !p.getDueDate().isAfter(today))
                .map(p -> mapParticipant(p, billMap.get(p.getBillId())))
                .collect(Collectors.toList());
    }

    @Override
    public SplitSummaryDto getSummary(String userId) {
        List<SplitParticipant> all = participantRepository.findByUserIdOrderByIdDesc(userId);
        BigDecimal totalLent = BigDecimal.ZERO;
        BigDecimal received = BigDecimal.ZERO;
        BigDecimal toReceive = BigDecimal.ZERO;
        long pendingCount = 0;
        long overdueCount = 0;
        long dueNowCount = 0;
        LocalDate today = LocalDate.now();

        for (SplitParticipant p : all) {
            BigDecimal share = nz(p.getShareAmount());
            BigDecimal paid = nz(p.getPaidAmount());
            BigDecimal rem = share.subtract(paid).max(BigDecimal.ZERO);
            totalLent = totalLent.add(share);
            received = received.add(paid);
            toReceive = toReceive.add(rem);

            if (rem.signum() > 0) {
                pendingCount++;
                if (p.getDueDate() != null && p.getDueDate().isBefore(today)) overdueCount++;
                if (p.getDueDate() != null && !p.getDueDate().isAfter(today)) dueNowCount++;
            }
        }

        return SplitSummaryDto.builder()
                .totalLent(totalLent)
                .totalToReceive(toReceive)
                .totalReceived(received)
                .pendingCount(pendingCount)
                .overdueCount(overdueCount)
                .dueNowCount(dueNowCount)
                .build();
    }

    @Override
    public SplitParticipantDto markReminderSent(String userId, Long participantId) {
        SplitParticipant p = participantRepository.findByIdAndUserId(participantId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));
        p.setReminderCount((p.getReminderCount() == null ? 0 : p.getReminderCount()) + 1);
        p.setLastReminderAt(new Timestamp(System.currentTimeMillis()));
        SplitParticipant saved = participantRepository.save(p);
        SplitBill bill = billRepository.findById(saved.getBillId()).orElse(null);
        return mapParticipant(saved, bill);
    }

    @Override
    @Transactional
    public SplitParticipantDto recordRepayment(RepaymentRequestDto request) {
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
        SplitParticipant p = participantRepository.findByIdAndUserId(request.getParticipantId(), request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));
        applyPayment(p, request.getAmount());
        SplitParticipant saved = participantRepository.save(p);
        SplitBill bill = billRepository.findById(saved.getBillId()).orElse(null);
        log.info("Recorded repayment userId={} participantId={} amount={} status={}", request.getUserId(), request.getParticipantId(), request.getAmount(), saved.getStatus());
        return mapParticipant(saved, bill);
    }

    @Override
    @Transactional
    public boolean deleteSplit(String userId, Long billId) {
        Optional<SplitBill> billOpt = billRepository.findByIdAndUserId(billId, userId);
        if (billOpt.isEmpty()) {
            return false;
        }
        participantRepository.deleteByBillId(billId);
        billRepository.delete(billOpt.get());
        return true;
    }

    @Override
    public String buildReminderMessage(SplitParticipantDto participant) {
        String name = participant.getFriendName() != null ? participant.getFriendName() : "there";
        String owner = participant.getOwnerName() != null && !participant.getOwnerName().isBlank()
                ? participant.getOwnerName() : "your friend";
        String amount = nz(participant.getRemainingAmount()).stripTrailingZeros().toPlainString();
        String title = participant.getBillTitle() != null ? " for " + participant.getBillTitle() : "";
        return "Hi " + name + ", u still need to pay " + owner + " Rs." + amount + title
                + ". Please settle up via UPI at your earliest convenience. - ExpenseTracker";
    }

    @Override
    @Transactional
    public int autoSettleFromCredit(String userId, BigDecimal amount, String senderName) {
        if (userId == null || amount == null || amount.signum() <= 0) {
            return 0;
        }
        String senderLower = senderName == null ? "" : senderName.toLowerCase(Locale.ROOT);
        if (senderLower.contains("salary") || senderLower.contains("payroll")) {
            return 0;
        }

        List<SplitParticipant> pending = participantRepository.findByUserIdOrderByIdDesc(userId).stream()
                .filter(p -> !isFullyPaid(p))
                .collect(Collectors.toList());
        if (pending.isEmpty()) {
            return 0;
        }

        Set<String> senderTokens = tokenize(senderName);
        SplitParticipant bestByName = null;
        int bestScore = 0;
        for (SplitParticipant p : pending) {
            Set<String> friendTokens = tokenize(p.getFriendName());
            int score = 0;
            for (String ft : friendTokens) {
                for (String st : senderTokens) {
                    if (ft.equals(st) || (ft.length() >= 4 && st.startsWith(ft)) || (st.length() >= 4 && ft.startsWith(st))) {
                        score++;
                        break;
                    }
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestByName = p;
            }
        }

        if (bestByName != null && bestScore >= 1) {
            BigDecimal remaining = remainingOf(bestByName);
            BigDecimal apply = amount.min(remaining.max(BigDecimal.ONE));
            applyPayment(bestByName, apply);
            participantRepository.save(bestByName);
            log.info("Auto-settled split via credit name match: participant={} amount={} from sender={}", bestByName.getFriendName(), apply, senderName);
            return 1;
        }

        // Fallback: only auto-settle by exact unique amount when sender name is absent/unclear
        List<SplitParticipant> exactMatches = pending.stream()
                .filter(p -> remainingOf(p).subtract(amount).abs().compareTo(BigDecimal.ONE) <= 0)
                .collect(Collectors.toList());
        if (exactMatches.size() == 1) {
            SplitParticipant match = exactMatches.get(0);
            applyPayment(match, remainingOf(match));
            participantRepository.save(match);
            log.info("Auto-settled split via unique amount match: participant={} amount={}", match.getFriendName(), amount);
            return 1;
        }

        return 0;
    }

    /** Hourly scheduled check that logs upcoming/overdue dues; app queries /splits/due to send SMS reminders. */
    @Scheduled(fixedRate = 3600000L, initialDelay = 60000L)
    public void scheduledDueCheck() {
        try {
            long totalPending = participantRepository.findAll().stream().filter(p -> !isFullyPaid(p)).count();
            log.info("Scheduled split check complete - unpaid friend shares across users: {}", totalPending);
        } catch (Exception ex) {
            log.warn("Scheduled split check failed: {}", ex.getMessage());
        }
    }

    private void applyPayment(SplitParticipant p, BigDecimal amount) {
        BigDecimal newPaid = nz(p.getPaidAmount()).add(amount);
        p.setPaidAmount(newPaid);
        if (newPaid.compareTo(nz(p.getShareAmount())) >= 0) {
            p.setStatus("PAID");
            if (p.getPaidAt() == null) {
                p.setPaidAt(new Timestamp(System.currentTimeMillis()));
            }
        } else {
            p.setStatus("PARTIAL");
        }
    }

    private boolean isFullyPaid(SplitParticipant p) {
        return nz(p.getShareAmount()).signum() > 0 && nz(p.getPaidAmount()).compareTo(nz(p.getShareAmount())) >= 0;
    }

    private BigDecimal remainingOf(SplitParticipant p) {
        return nz(p.getShareAmount()).subtract(nz(p.getPaidAmount())).max(BigDecimal.ZERO);
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private String cleanPhone(String phone) {
        if (phone == null) return null;
        String cleaned = phone.replaceAll("[^0-9+]", "");
        return cleaned.isEmpty() ? null : cleaned;
    }

    private Set<String> tokenize(String text) {
        if (text == null) return Collections.emptySet();
        String cleaned = text.toLowerCase(Locale.ROOT).replace('@', ' ');
        String[] parts = cleaned.split("[^a-z0-9]+");
        Set<String> out = new HashSet<>();
        for (String part : parts) {
            if (part.length() >= 3 && !STOP_WORDS.contains(part)) {
                out.add(part);
            }
        }
        return out;
    }

    private SplitParticipantDto mapParticipant(SplitParticipant p, SplitBill bill) {
        LocalDate today = LocalDate.now();
        BigDecimal remaining = remainingOf(p);
        boolean paid = isFullyPaid(p);
        boolean overdue = !paid && p.getDueDate() != null && p.getDueDate().isBefore(today);

        String status;
        if (paid) {
            status = "PAID";
        } else if (overdue) {
            status = "OVERDUE";
        } else if (nz(p.getPaidAmount()).signum() > 0) {
            status = "PARTIAL";
        } else {
            status = "PENDING";
        }

        Long daysUntilDue = p.getDueDate() != null ? ChronoUnit.DAYS.between(today, p.getDueDate()) : null;

        return SplitParticipantDto.builder()
                .id(p.getId())
                .billId(p.getBillId())
                .billTitle(bill != null ? bill.getTitle() : "Bill")
                .ownerName(bill != null ? bill.getOwnerName() : "your friend")
                .userId(p.getUserId())
                .friendName(p.getFriendName())
                .friendPhone(p.getFriendPhone())
                .shareAmount(nz(p.getShareAmount()))
                .paidAmount(nz(p.getPaidAmount()))
                .remainingAmount(remaining)
                .status(status)
                .overdue(overdue)
                .daysUntilDue(daysUntilDue)
                .dueDate(p.getDueDate() != null ? p.getDueDate().toString() : null)
                .reminderCount(p.getReminderCount() == null ? 0 : p.getReminderCount())
                .lastReminderAt(p.getLastReminderAt())
                .paidAt(p.getPaidAt())
                .build();
    }

    private SplitBillDto mapBill(SplitBill b, List<SplitParticipantDto> participants) {
        return SplitBillDto.builder()
                .id(b.getId())
                .userId(b.getUserId())
                .ownerName(b.getOwnerName())
                .title(b.getTitle())
                .totalAmount(b.getTotalAmount())
                .billDate(b.getBillDate() != null ? b.getBillDate().toString() : null)
                .dueDays(b.getDueDays())
                .createdAt(b.getCreatedAt())
                .participants(participants)
                .build();
    }
}
