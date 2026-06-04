package com.ziyo.finance.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BudgetResponse(
        Long id,
        BigDecimal amountLimit,
        Integer month,
        Integer year,
        Long categoryId,
        String categoryName,
        Long userId,
        LocalDateTime createdAt
) {
}