package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.TransactionRequest;
import com.ziyo.finance.dto.response.CategoryExpenseResponse;
import com.ziyo.finance.dto.response.IncomeVsExpenseResponse;
import com.ziyo.finance.dto.response.MonthlySummaryResponse;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.enums.TransactionType;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;

    public MonthlySummaryResponse getMonthlySummary(int month, int year){
        validateMonth(month);
        User user = currentUserService.getCurrentUser();

        BigDecimal totalIncome=transactionRepository.sumByUserAndTypeAndMonthAndYear(
                user,
                TransactionType.INCOME,
                month,
                year
        );

        BigDecimal totalExpense=transactionRepository.sumByUserAndTypeAndMonthAndYear(
                user,
                TransactionType.EXPENSE,
                month,year
        );

        BigDecimal balance=totalIncome.subtract(totalExpense);

        return new MonthlySummaryResponse(
                month,
                year,
                totalIncome,
                totalExpense,
                balance
        );
    }

    public List<CategoryExpenseResponse> getExpensesByCategory(int month, int year){
        validateMonth(month);
        User user = currentUserService.getCurrentUser();
        return transactionRepository.getExpensesByCategory(user,month,year);
    }

    public List<IncomeVsExpenseResponse> getIncomeVsExpense(int year){
        User user = currentUserService.getCurrentUser();

        List<IncomeVsExpenseResponse> result=new ArrayList<>();

        for (int month=1; month<=12; month++){
            BigDecimal income=transactionRepository.sumByUserAndTypeAndYearAndMonth(
                    user,
                    TransactionType.INCOME,
                    year,
                    month
            );

            BigDecimal expense=transactionRepository.sumByUserAndTypeAndYearAndMonth(
                    user,
                    TransactionType.EXPENSE,
                    year,
                    month
            );
            result.add(new IncomeVsExpenseResponse(
                    month,
                    income,
                    expense,
                    income.subtract(expense)
            ));
        }
        return result;
    }
    private void validateMonth(int month){
        if (month<1 || month>12){
            throw new BadRequestException("Month must be between 1 and 12");
        }
    }

}
