package com.example.transaction_service.scheduler;

import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.kafka.KafkaProducer;
import com.example.transaction_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionOutboxProcessor {

    private final TransactionRepository repository;
    private final KafkaProducer kafkaProducer;
    private final OutboxUpdateHelper updateHelper;

    @Scheduled(fixedDelay = 120000)
    public void processOutbox() {
        List<Transaction> pendingTransactions = repository.findByStatus(
                "PENDING",
                PageRequest.of(0, 50)
        );

        if (pendingTransactions.isEmpty()) {
            return;
        }

        for (Transaction tx : pendingTransactions) {
            if (tx.getRetryCount() >= 5) {
                updateHelper.updateStatus(tx.getId(), "FAILED");
                log.error("Transaction {} marked FAILED after exhausting retries.", tx.getId());
                continue;
            }

            boolean dynamicLockAcquired = updateHelper.transitionToDelivering(tx.getId(), tx.getRetryCount());

            if (dynamicLockAcquired) {
                Transaction activeTx = repository.findById(tx.getId()).orElse(tx);

                kafkaProducer.sendEventAsync(activeTx.getId().toString(), activeTx.toString())
                        .whenComplete((result, exception) -> {
                            if (exception == null) {

                                updateHelper.updateStatus(activeTx.getId(), "PUBLISHED");
                                log.info("Successfully published transaction ID: {} to Kafka topic.", activeTx.getId());
                            } else {
                                log.warn("Failed to publish transaction ID: {}. Reason: {}. Rolling back to PENDING.",
                                        activeTx.getId(), exception.getMessage());
                                updateHelper.updateStatus(activeTx.getId(), "PENDING");
                            }
                        });
            }
        }
    }
}