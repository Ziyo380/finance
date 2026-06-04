package com.ziyo.finance.dto.request;

import com.ziyo.finance.enums.TransactionType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionRequest(
        @NotNull(message = "Amount is requiered")
        @DecimalMin(value = "0.01",message = "Amount must be  greater than 0")
        BigDecimal amount,

        @Size(max = 255,message = "Description must not exceed 255 characters")
        String description,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate,

        @NotNull(message = "Category id is required")
        Long categoryId
) {
}
