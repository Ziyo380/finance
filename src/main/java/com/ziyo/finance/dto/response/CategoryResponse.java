package com.ziyo.finance.dto.response;

import com.ziyo.finance.enums.TransactionType;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long id,
        String name,
        TransactionType type,
        Long userId,
        LocalDateTime createdAt
) {
}
