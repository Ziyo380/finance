package com.ziyo.finance.controller;

import com.ziyo.finance.dto.response.CategoryExpenseResponse;
import com.ziyo.finance.dto.response.IncomeVsExpenseResponse;
import com.ziyo.finance.dto.response.MonthlySummaryResponse;
import com.ziyo.finance.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/monthly-summary")
    public MonthlySummaryResponse getMonthlySummary(
            @RequestParam int month,
            @RequestParam int year
    ){
        return statisticsService.getMonthlySummary(month, year);
    }

    @GetMapping("/expenses-by-category")
    public List<CategoryExpenseResponse> getExpensesByCategory(
            @RequestParam int month,
            @RequestParam int year
    ){
        return statisticsService.getExpensesByCategory(month, year);
    }

    @GetMapping("/income-vs-expense")
    public List<IncomeVsExpenseResponse> getIncomeVsExpense(
            @RequestParam int year
    ){
        return statisticsService.getIncomeVsExpense(year);
    }
}
