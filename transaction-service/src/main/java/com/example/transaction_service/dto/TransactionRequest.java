package com.example.transaction_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequest {
    @NotBlank(message = "Source account is mandatory")
    @Size(min = 5, max = 20, message = "Account number must be between 5 and 20 characters")
    private String sourceAccount;

    @NotBlank(message = "Destination account is mandatory")
    @Size(min = 5, max = 20, message = "Account number must be between 5 and 20 characters")
    private String destinationAccount;

    @NotNull(message = "Amount is mandatory")
    @DecimalMin(value = "1", message = "Amount must be greater than 0")
    private BigDecimal amount;
}