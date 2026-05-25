package com.example.transaction_service.service;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.entity.Account;
import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.repository.AccountRepository;
import com.example.transaction_service.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private TransactionService transactionService;

    private TransactionRequest request;
    private Account sourceAccount;
    private Account destinationAccount;

    @BeforeEach
    void setUp() {
        request = new TransactionRequest();
        request.setSourceAccount("SRC123");
        request.setDestinationAccount("DEST456");
        request.setAmount(new BigDecimal("50.00"));

        sourceAccount = new Account();
        sourceAccount.setAccountNumber("SRC123");
        sourceAccount.setBalance(new BigDecimal("200.00"));

        destinationAccount = new Account();
        destinationAccount.setAccountNumber("DEST456");
        destinationAccount.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void createTransaction_Success() {
        when(accountRepository.findById("SRC123")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById("DEST456")).thenReturn(Optional.of(destinationAccount));

        Transaction mockSavedTransaction = new Transaction();
        mockSavedTransaction.setId(100L);
        mockSavedTransaction.setStatus("PENDING");

        when(transactionRepository.save(any(Transaction.class))).thenReturn(mockSavedTransaction);

        Transaction result = transactionService.createTransaction(request);

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_ThrowsException_WhenSourceAccountNotFound() {
        when(accountRepository.findById("SRC123")).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                transactionService.createTransaction(request)
        );

        assertTrue(exception.getMessage().contains("Source account SRC123 does not exist."));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransaction_ThrowsException_WhenDestinationAccountNotFound() {
        when(accountRepository.findById("SRC123")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById("DEST456")).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                transactionService.createTransaction(request)
        );

        assertTrue(exception.getMessage().contains("Destination account DEST456 does not exist."));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransaction_ThrowsException_WhenInsufficientBalance() {
        sourceAccount.setBalance(new BigDecimal("10.00")); // Less than request amount of 50.00
        when(accountRepository.findById("SRC123")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById("DEST456")).thenReturn(Optional.of(destinationAccount));

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                transactionService.createTransaction(request)
        );

        assertTrue(exception.getMessage().contains("Insufficient balance in source account"));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void getTransactionStatus_Success() {
        Transaction tx = new Transaction();
        tx.setId(1L);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(tx));

        Transaction result = transactionService.getTransactionStatus(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getTransactionStatus_NotFound() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> transactionService.getTransactionStatus(1L));
    }
}