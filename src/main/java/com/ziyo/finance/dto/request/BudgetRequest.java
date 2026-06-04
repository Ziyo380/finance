package com.ziyo.finance.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BudgetRequest(

        @NotNull(message = "Amount limit is required")
        @DecimalMin(value = "0.01", message = "Amount limit must be greater than 0")
        BigDecimal amountLimit,

        @NotNull(message = "Month is required")
        @Min(value = 1, message = "Month must be between 1 and 12")
        @Max(value = 12, message = "Month must be between 1 and 12")
        Integer month,

        @NotNull(message = "Year is required")
        @Min(value = 2000, message = "Year must be greater than or equal to 2000")
        Integer year,

        @NotNull(message = "Category id is required")
        Long categoryId
) {
}
