package com.ziyo.finance.dto.response;

import com.ziyo.finance.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        BigDecimal amount,
        String description,
        TransactionType type,
        LocalDate transactionDate,
        Long categoryId,
        String categoryName,
        Long userId,
        LocalDateTime createdAt
) {
}
