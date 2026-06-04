package com.ziyo.finance.dto.response;

import java.math.BigDecimal;

public record IncomeVsExpenseResponse(
        int month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) {
}
