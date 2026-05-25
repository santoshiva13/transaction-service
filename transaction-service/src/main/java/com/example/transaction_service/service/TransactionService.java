package com.example.transaction_service.service;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.entity.Account;
import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.repository.AccountRepository;
import com.example.transaction_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository; // Used only for initial validation

    @Transactional
    public Transaction createTransaction(TransactionRequest request) {

        // 1. Validate Source Account Existence
        Account sourceAccount = accountRepository.findById(request.getSourceAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account " + request.getSourceAccount() + " does not exist."));

        // 2. Validate Destination Account Existence
        accountRepository.findById(request.getDestinationAccount())
                .orElseThrow(() -> new IllegalArgumentException("Destination account " + request.getDestinationAccount() + " does not exist."));

        // 3. Validate Sufficient Balance
        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance in source account. Available Balance: " + sourceAccount.getBalance());
        }

        // 4. Map Request to Entity and Save if Validation Passes
        Transaction transaction = new Transaction();
        transaction.setSourceAccount(request.getSourceAccount());
        transaction.setDestinationAccount(request.getDestinationAccount());
        transaction.setAmount(request.getAmount());
        transaction.setStatus("PENDING");
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setRetryCount(0);

        return transactionRepository.save(transaction);
    }

    public Transaction getTransactionStatus(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with ID: " + id));
    }
}