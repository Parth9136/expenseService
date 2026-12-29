package com.expense.service.service;

import com.expense.service.dto.*;

import java.math.BigDecimal;
import java.util.List;

public interface SplitService {
    SplitBillDto createSplit(CreateSplitRequestDto request);

    List<SplitBillDto> getSplits(String userId);

    List<SplitParticipantDto> getDueReminders(String userId);

    SplitSummaryDto getSummary(String userId);

    SplitParticipantDto markReminderSent(String userId, Long participantId);

    SplitParticipantDto recordRepayment(RepaymentRequestDto request);

    boolean deleteSplit(String userId, Long billId);

    String buildReminderMessage(SplitParticipantDto participant);

    int autoSettleFromCredit(String userId, BigDecimal amount, String senderName);
}
