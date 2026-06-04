package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.AddMoneyRequest;
import com.ziyo.finance.dto.request.SavingGoalRequest;
import com.ziyo.finance.dto.response.SavingGoalResponse;
import com.ziyo.finance.entity.SavingGoal;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.exception.ResourceNotFoundException;
import com.ziyo.finance.repository.SavingGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SavingGoalService {

    private final SavingGoalRepository savingGoalRepository;
    private final CurrentUserService currentUserService;

    public SavingGoalResponse create(SavingGoalRequest request) {
        User user = currentUserService.getCurrentUser();

        BigDecimal currentAmount = request.currentAmount() == null
                ? BigDecimal.ZERO
                : request.currentAmount();

        if (currentAmount.compareTo(request.targetAmount()) > 0) {
            throw new BadRequestException("Current amount cannot be greater than target amount");
        }

        SavingGoal savingGoal = SavingGoal.builder()
                .name(request.name())
                .targetAmount(request.targetAmount())
                .currentAmount(currentAmount)
                .user(user)
                .build();

        SavingGoal savedSavingGoal = savingGoalRepository.save(savingGoal);

        return mapToResponse(savedSavingGoal);
    }

    public List<SavingGoalResponse> getAllByCurrentUser() {
        User user = currentUserService.getCurrentUser();

        return savingGoalRepository.findAllByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SavingGoalResponse getById(Long id) {
        User user = currentUserService.getCurrentUser();

        SavingGoal savingGoal = savingGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Saving goal not found"));

        return mapToResponse(savingGoal);
    }

    public SavingGoalResponse addMoney(Long id, AddMoneyRequest request) {
        User user = currentUserService.getCurrentUser();

        SavingGoal savingGoal = savingGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Saving goal not found"));

        BigDecimal newCurrentAmount = savingGoal.getCurrentAmount().add(request.amount());

        if (newCurrentAmount.compareTo(savingGoal.getTargetAmount()) > 0) {
            throw new BadRequestException("Current amount cannot be greater than target amount");
        }

        savingGoal.setCurrentAmount(newCurrentAmount);

        SavingGoal updatedSavingGoal = savingGoalRepository.save(savingGoal);

        return mapToResponse(updatedSavingGoal);
    }

    public void delete(Long id) {
        User user = currentUserService.getCurrentUser();

        SavingGoal savingGoal = savingGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Saving goal not found"));

        savingGoalRepository.delete(savingGoal);
    }

    private SavingGoalResponse mapToResponse(SavingGoal savingGoal) {
        return new SavingGoalResponse(
                savingGoal.getId(),
                savingGoal.getName(),
                savingGoal.getTargetAmount(),
                savingGoal.getCurrentAmount(),
                calculateProgressPercentage(savingGoal),
                savingGoal.getUser().getId(),
                savingGoal.getCreatedAt()
        );
    }

    private BigDecimal calculateProgressPercentage(SavingGoal savingGoal) {
        return savingGoal.getCurrentAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(savingGoal.getTargetAmount(), 2, RoundingMode.HALF_UP);
    }
}
