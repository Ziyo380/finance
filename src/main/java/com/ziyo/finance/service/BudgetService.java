package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.BudgetRequest;
import com.ziyo.finance.dto.response.BudgetCheckResponse;
import com.ziyo.finance.dto.response.BudgetResponse;
import com.ziyo.finance.entity.Budget;
import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.enums.BudgetStatus;
import com.ziyo.finance.enums.TransactionType;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.exception.ResourceNotFoundException;
import com.ziyo.finance.repository.BudgetRepository;
import com.ziyo.finance.repository.CategoryRepository;
import com.ziyo.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;

    public BudgetResponse create(BudgetRequest request) {
        User user = currentUserService.getCurrentUser();

        Category category = categoryRepository.findByIdAndUser(request.categoryId(), user)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (category.getType() != TransactionType.EXPENSE) {
            throw new BadRequestException("Budget can be created only for EXPENSE categories");
        }

        if (budgetRepository.existsByUserAndCategoryAndMonthAndYear(
                user,
                category,
                request.month(),
                request.year()
        )) {
            throw new BadRequestException("Budget already exists for this category and month");
        }

        Budget budget = Budget.builder()
                .amountLimit(request.amountLimit())
                .month(request.month())
                .year(request.year())
                .category(category)
                .user(user)
                .build();

        Budget savedBudget = budgetRepository.save(budget);

        return mapToResponse(savedBudget);
    }

    public List<BudgetResponse> getAllByCurrentUser() {
        User user = currentUserService.getCurrentUser();

        return budgetRepository.findAllByUserOrderByYearDescMonthDesc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public BudgetResponse getById(Long id) {
        User user = currentUserService.getCurrentUser();

        Budget budget = budgetRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        return mapToResponse(budget);
    }

    public void delete(Long id) {
        User user = currentUserService.getCurrentUser();

        Budget budget = budgetRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        budgetRepository.delete(budget);
    }

    public List<BudgetCheckResponse> checkBudgets(Integer month, Integer year) {
        User user = currentUserService.getCurrentUser();

        List<Budget> budgets = budgetRepository.findAllByUserAndMonthAndYear(user, month, year);

        return budgets.stream()
                .map(this::mapToBudgetCheckResponse)
                .toList();
    }

    private BudgetCheckResponse mapToBudgetCheckResponse(Budget budget) {
        BigDecimal spent = transactionRepository.sumExpensesByUserAndCategoryAndMonthAndYear(
                budget.getUser(),
                budget.getCategory(),
                budget.getMonth(),
                budget.getYear()
        );

        BigDecimal remaining = budget.getAmountLimit().subtract(spent);

        BudgetStatus status = spent.compareTo(budget.getAmountLimit()) > 0
                ? BudgetStatus.EXCEEDED
                : BudgetStatus.OK;

        return new BudgetCheckResponse(
                budget.getId(),
                budget.getCategory().getName(),
                budget.getAmountLimit(),
                spent,
                remaining,
                status
        );
    }

    private BudgetResponse mapToResponse(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                budget.getAmountLimit(),
                budget.getMonth(),
                budget.getYear(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getUser().getId(),
                budget.getCreatedAt()
        );
    }
}
