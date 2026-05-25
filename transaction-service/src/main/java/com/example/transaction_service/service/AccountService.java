package com.example.transaction_service.service;

import com.example.transaction_service.entity.Account;
import com.example.transaction_service.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void settleAccountBalances(String sourceAccountNumber, String destinationAccountNumber, BigDecimal amount) {

        Account sourceAccount = accountRepository.findById(sourceAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found: " + sourceAccountNumber));

        Account destinationAccount = accountRepository.findById(destinationAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found: " + destinationAccountNumber));

        // Re-verify balance capacity inside the isolated settlement process block
        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance at execution phase.");
        }

        // Update balances
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
        destinationAccount.setBalance(destinationAccount.getBalance().add(amount));

        // Save states back to H2 database
        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);
    }
}