package com.ziyo.finance.controller;

import com.ziyo.finance.dto.request.BudgetRequest;
import com.ziyo.finance.dto.response.BudgetCheckResponse;
import com.ziyo.finance.dto.response.BudgetResponse;
import com.ziyo.finance.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse create(@Valid @RequestBody BudgetRequest request) {
        return budgetService.create(request);
    }

    @GetMapping
    public List<BudgetResponse> getAllByCurrentUser() {
        return budgetService.getAllByCurrentUser();
    }

    @GetMapping("/{id}")
    public BudgetResponse getById(@PathVariable Long id) {
        return budgetService.getById(id);
    }

    @GetMapping("/check")
    public List<BudgetCheckResponse> checkBudgets(
            @RequestParam Integer month,
            @RequestParam Integer year
    ) {
        return budgetService.checkBudgets(month, year);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        budgetService.delete(id);
    }
}
