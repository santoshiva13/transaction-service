package com.example.transaction_service.scheduler;

import com.example.transaction_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OutboxUpdateHelper {
    private final TransactionRepository repository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean transitionToDelivering(Long id, int currentRetryCount) {
        return repository.findById(id).map(tx -> {
            if ("PENDING".equals(tx.getStatus())) {
                tx.setStatus("DELIVERING");
                tx.setRetryCount(currentRetryCount + 1);
                repository.save(tx);
                return true;
            }
            return false;
        }).orElse(false);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateStatus(Long id, String targetStatus) {
        repository.findById(id).ifPresent(tx -> {
            tx.setStatus(targetStatus);
            repository.save(tx);
        });
    }
}