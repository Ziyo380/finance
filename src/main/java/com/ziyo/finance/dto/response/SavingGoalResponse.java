package com.ziyo.finance.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavingGoalResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal progressPercentage,
        Long userId,
        LocalDateTime createdAt
) {
}
