package com.example.transaction_service.controller;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.entity.Transaction;
import com.example.transaction_service.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    public ResponseEntity<Transaction> submitTransaction(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(service.createTransaction(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTransactionStatus(id));
    }
}