package com.ziyo.finance.dto.response;

import com.ziyo.finance.enums.BudgetStatus;

import java.math.BigDecimal;

public record BudgetCheckResponse(
        Long budgetId,
        String categoryName,
        BigDecimal budgetLimit,
        BigDecimal spent,
        BigDecimal remaining,
        BudgetStatus status
) {
}