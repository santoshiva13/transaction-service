package com.example.transaction_service.service;

import com.example.transaction_service.entity.Account;
import com.example.transaction_service.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account sourceAccount;
    private Account destinationAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = new Account();
        sourceAccount.setAccountNumber("ACC1");
        sourceAccount.setBalance(new BigDecimal("500.00"));

        destinationAccount = new Account();
        destinationAccount.setAccountNumber("ACC2");
        destinationAccount.setBalance(new BigDecimal("200.00"));
    }

    @Test
    void settleAccountBalances_Success() {
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById("ACC2")).thenReturn(Optional.of(destinationAccount));

        accountService.settleAccountBalances("ACC1", "ACC2", new BigDecimal("100.00"));

        assertEquals(new BigDecimal("400.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("300.00"), destinationAccount.getBalance());

        verify(accountRepository, times(1)).save(sourceAccount);
        verify(accountRepository, times(1)).save(destinationAccount);
    }

    @Test
    void settleAccountBalances_ThrowsException_WhenExecutionPhaseBalanceIsInsufficient() {
        // Balance became low right before execution block processed it
        sourceAccount.setBalance(new BigDecimal("20.00"));
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById("ACC2")).thenReturn(Optional.of(destinationAccount));

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                accountService.settleAccountBalances("ACC1", "ACC2", new BigDecimal("100.00"))
        );

        assertEquals("Insufficient balance at execution phase.", exception.getMessage());
        verify(accountRepository, never()).save(any());
    }
}