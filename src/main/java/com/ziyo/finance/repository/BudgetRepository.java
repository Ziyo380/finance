package com.ziyo.finance.repository;

import com.ziyo.finance.entity.Budget;
import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findAllByUserOrderByYearDescMonthDesc(User user);

    Optional<Budget> findByIdAndUser(Long id, User user);

    boolean existsByUserAndCategoryAndMonthAndYear(
            User user,
            Category category,
            Integer month,
            Integer year
    );

    List<Budget> findAllByUserAndMonthAndYear(User user, Integer month, Integer year);
}