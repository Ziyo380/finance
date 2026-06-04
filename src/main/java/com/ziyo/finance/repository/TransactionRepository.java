package com.ziyo.finance.repository;

import com.ziyo.finance.dto.response.CategoryExpenseResponse;
import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.Transaction;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByUserOrderByTransactionDateDesc(User user);

    Optional<Transaction> findByIdAndUser(Long id, User user);

    @Query("""
            SELECT t FROM Transaction t
            WHERE t.user = :user
              AND (:type IS NULL OR t.type = :type)
              AND (:categoryId IS NULL OR t.category.id = :categoryId)
              AND (:fromDate IS NULL OR t.transactionDate >= :fromDate)
              AND (:toDate IS NULL OR t.transactionDate <= :toDate)
            ORDER BY t.transactionDate DESC
            """)
    List<Transaction> filterTransactions(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("categoryId") Long categoryId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user = :user
          AND t.type = :type
          AND MONTH(t.transactionDate) = :month
          AND YEAR(t.transactionDate) = :year
        """)
    BigDecimal sumByUserAndTypeAndMonthAndYear(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("month") int month,
            @Param("year") int year
    );

    @Query("""
        SELECT new com.ziyo.finance.dto.response.CategoryExpenseResponse(
            t.category.name,
            COALESCE(SUM(t.amount), 0)
        )
        FROM Transaction t
        WHERE t.user = :user
          AND t.type = com.ziyo.finance.enums.TransactionType.EXPENSE
          AND MONTH(t.transactionDate) = :month
          AND YEAR(t.transactionDate) = :year
        GROUP BY t.category.name
        ORDER BY SUM(t.amount) DESC
        """)
    List<CategoryExpenseResponse> getExpensesByCategory(
            @Param("user") User user,
            @Param("month") int month,
            @Param("year") int year
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user = :user
          AND t.type = :type
          AND YEAR(t.transactionDate) = :year
          AND MONTH(t.transactionDate) = :month
        """)
    BigDecimal sumByUserAndTypeAndYearAndMonth(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("year") int year,
            @Param("month") int month
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user = :user
          AND t.category = :category
          AND t.type = com.ziyo.finance.enums.TransactionType.EXPENSE
          AND MONTH(t.transactionDate) = :month
          AND YEAR(t.transactionDate) = :year
        """)
    BigDecimal sumExpensesByUserAndCategoryAndMonthAndYear(
            @Param("user") User user,
            @Param("category") Category category,
            @Param("month") int month,
            @Param("year") int year
    );
}