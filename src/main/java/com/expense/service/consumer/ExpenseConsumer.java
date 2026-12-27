package com.expense.service.consumer;

import com.expense.service.dto.ExpenseDto;
import com.expense.service.service.ExpenseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ExpenseConsumer {

    private static final Logger log = LoggerFactory.getLogger(ExpenseConsumer.class);

    private final ExpenseService expenseService;
    private final ObjectMapper objectMapper;

    public ExpenseConsumer(ExpenseService expenseService, ObjectMapper objectMapper) {
        this.expenseService = expenseService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic.expense:expense_service}", groupId = "${spring.kafka.consumer.group-id:expense-info-consumer-group}")
    public void listen(ConsumerRecord<String, String> record) {
        try {
            ExpenseDto expenseDto = objectMapper.readValue(record.value(), ExpenseDto.class);
            if ((expenseDto.getUserId() == null || expenseDto.getUserId().isBlank()) && record.key() != null) {
                expenseDto.setUserId(record.key());
            }
            expenseService.createExpense(expenseDto);
            log.info("Consumed expense event key={} userId={} amount={}", record.key(), expenseDto.getUserId(), expenseDto.getAmount());
        } catch (Exception ex) {
            log.error("Failed to consume expense event: {}", record.value(), ex);
        }
    }
}
