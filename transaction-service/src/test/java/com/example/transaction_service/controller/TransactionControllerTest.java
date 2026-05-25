package com.example.transaction_service.controller;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    private TransactionRequest validRequest;
    private Transaction mockTransaction;

    @BeforeEach
    void setUp() {
        validRequest = new TransactionRequest();
        validRequest.setSourceAccount("ACC123");
        validRequest.setDestinationAccount("ACC456");
        validRequest.setAmount(new BigDecimal("100.00"));

        mockTransaction = new Transaction();
        mockTransaction.setId(1L);
        mockTransaction.setSourceAccount("ACC123");
        mockTransaction.setDestinationAccount("ACC456");
        mockTransaction.setAmount(new BigDecimal("100.00"));
        mockTransaction.setStatus("PENDING");
        mockTransaction.setCreatedAt(LocalDateTime.now());
        mockTransaction.setRetryCount(0);
    }

    @Test
    void submitTransaction_ShouldReturnOk_WhenRequestIsValid() throws Exception {
        when(transactionService.createTransaction(any(TransactionRequest.class))).thenReturn(mockTransaction);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.sourceAccount").value("ACC123"));
    }

    @Test
    void getStatus_ShouldReturnTransaction_WhenIdExists() throws Exception {
        when(transactionService.getTransactionStatus(1L)).thenReturn(mockTransaction);

        mockMvc.perform(get("/api/transactions/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}