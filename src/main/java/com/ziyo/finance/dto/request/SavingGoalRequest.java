package com.ziyo.finance.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SavingGoalRequest(
        @NotBlank(message = "Saving goal name is required")
        @Size(min = 2, max = 100, message = "Saving goal name must be between 2 and 100 characters")
        String name,

        @NotNull(message = "Target amount is required")
        @DecimalMin(value = "0.01", message = "Target amount must be greater than 0")
        BigDecimal targetAmount,

        @DecimalMin(value = "0.00", message = "Current amount must be greater than or equal to 0")
        BigDecimal currentAmount
) {
}
