package com.ziyo.finance.dto.response;

import java.math.BigDecimal;

public record CategoryExpenseResponse(
        String categoryName,
        BigDecimal totalAmount
) {
}
