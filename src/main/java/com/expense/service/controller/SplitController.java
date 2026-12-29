package com.expense.service.controller;

import com.expense.service.dto.*;
import com.expense.service.service.SplitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expense/v1/splits")
public class SplitController {

    private final SplitService splitService;

    public SplitController(SplitService splitService) {
        this.splitService = splitService;
    }

    @PostMapping
    public ResponseEntity<?> createSplit(@Valid @RequestBody CreateSplitRequestDto request) {
        try {
            return new ResponseEntity<>(splitService.createSplit(request), HttpStatus.CREATED);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to create split"));
        }
    }

    @GetMapping
    public ResponseEntity<List<SplitBillDto>> getSplits(@RequestParam("user_id") String userId) {
        return new ResponseEntity<>(splitService.getSplits(userId), HttpStatus.OK);
    }

    @GetMapping("/due")
    public ResponseEntity<List<SplitParticipantDto>> getDueReminders(@RequestParam("user_id") String userId) {
        return new ResponseEntity<>(splitService.getDueReminders(userId), HttpStatus.OK);
    }

    @GetMapping("/summary")
    public ResponseEntity<SplitSummaryDto> getSummary(@RequestParam("user_id") String userId) {
        return new ResponseEntity<>(splitService.getSummary(userId), HttpStatus.OK);
    }

    @PostMapping("/reminder-sent")
    public ResponseEntity<SplitParticipantDto> reminderSent(@RequestBody Map<String, Object> body) {
        try {
            String userId = String.valueOf(body.get("user_id"));
            Long participantId = Long.valueOf(String.valueOf(body.get("participant_id")));
            return new ResponseEntity<>(splitService.markReminderSent(userId, participantId), HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/repay")
    public ResponseEntity<?> repay(@Valid @RequestBody RepaymentRequestDto request) {
        try {
            return new ResponseEntity<>(splitService.recordRepayment(request), HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/preview-message")
    public ResponseEntity<Map<String, String>> previewMessage(@RequestParam("user_id") String userId,
                                                              @RequestParam("participant_id") Long participantId) {
        try {
            // Build DTO via summary lookup
            List<SplitBillDto> bills = splitService.getSplits(userId);
            return bills.stream()
                    .flatMap(b -> b.getParticipants().stream())
                    .filter(p -> p.getId().equals(participantId))
                    .findFirst()
                    .map(p -> ResponseEntity.ok(Map.of("message", splitService.buildReminderMessage(p))))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{billId}")
    public ResponseEntity<?> deleteSplit(@PathVariable("billId") Long billId, @RequestParam("user_id") String userId) {
        boolean deleted = splitService.deleteSplit(userId, billId);
        if (deleted) {
            return new ResponseEntity<>(Map.of("deleted", true), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
