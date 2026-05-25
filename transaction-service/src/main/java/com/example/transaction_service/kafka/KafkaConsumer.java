package com.example.transaction_service.kafka;

import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.repository.TransactionRepository;
import com.example.transaction_service.scheduler.OutboxUpdateHelper;
import com.example.transaction_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumer {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final OutboxUpdateHelper outboxUpdateHelper;

    @KafkaListener(
            topics = "${app.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTransactionEvent(ConsumerRecord<String, String> record) {
        log.info("----------------------------------------------------------------");
        log.info("RECEIVED KAFKA EVENT FOR PROCESSING ASYNCHRONOUSLY");

        Long transactionId = Long.parseLong(record.key());

        if (record.value() != null && record.value().contains("fail")) {
            log.error("Simulating business/infrastructure processing exception for ID: {}", record.key());
            outboxUpdateHelper.updateStatus(transactionId, "FAILED");
            throw new RuntimeException("Settlement engine processing failed natively.");
        }

        try {
            Transaction tx = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new IllegalArgumentException("Transaction database record not found for ID: " + transactionId));

            if (!"PUBLISHED".equals(tx.getStatus())) {
                log.warn("Skipping consumer execution for ID: {}. Expected status 'PUBLISHED' but found '{}'",
                        transactionId, tx.getStatus());
                return;
            }

            accountService.settleAccountBalances(tx.getSourceAccount(), tx.getDestinationAccount(), tx.getAmount());
            log.info("Account balances successfully shifted for transaction ID: {}", transactionId);

            outboxUpdateHelper.updateStatus(transactionId, "SUCCESSFUL");

            Thread.sleep(1000);
            log.info("Asynchronous downstream processing completed for transaction ID: {}", record.key());
        } catch (InterruptedException e) {
            log.error("Async processing interrupted for transaction ID: {}", record.key(), e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("Failed to execute balance adjustment for transaction ID: {}. Error: {}", transactionId, e.getMessage());
            outboxUpdateHelper.updateStatus(transactionId, "FAILED");
        }
        log.info("----------------------------------------------------------------");
    }
}