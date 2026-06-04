package com.ziyo.finance.repository;

import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {
    List<Category> findAllByUser(User user);

    Optional<Category> findByIdAndUser(Long id, User user);

   boolean existsByNameAndTypeAndUser(String name, TransactionType type, User user);
}
