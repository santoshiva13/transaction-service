package com.example.transaction_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {

    @Id
    // Reference custom identifier mapping engine
    @GenericGenerator(name = "custom_id_generator", strategy = "com.example.transaction_service.generator.CustomIdGenerator")
    @GeneratedValue(generator = "custom_id_generator")
    private Long id;

    private String sourceAccount;
    private String destinationAccount;
    private BigDecimal amount;

    private String status; // PENDING, DELIVERING, PUBLISHED, SUCCESSFUL, FAILED

    private LocalDateTime createdAt;
    private int retryCount;
}