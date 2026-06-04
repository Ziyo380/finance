package com.ziyo.finance.dto.request;

import com.ziyo.finance.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(min = 2, max = 100, message = "Category must be between 2 and 100 characters")
        String name,

        @NotNull(message = "Category type is required")
        TransactionType type
) {
}
