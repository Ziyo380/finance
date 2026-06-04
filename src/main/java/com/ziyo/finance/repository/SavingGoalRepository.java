package com.ziyo.finance.repository;

import com.ziyo.finance.entity.SavingGoal;
import com.ziyo.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavingGoalRepository extends JpaRepository<SavingGoal, Long> {

    List<SavingGoal> findAllByUserOrderByCreatedAtDesc(User user);

    Optional<SavingGoal> findByIdAndUser(Long id, User user);
}
