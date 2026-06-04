package com.ziyo.finance.controller;

import com.ziyo.finance.dto.request.AddMoneyRequest;
import com.ziyo.finance.dto.request.SavingGoalRequest;
import com.ziyo.finance.dto.response.SavingGoalResponse;
import com.ziyo.finance.service.SavingGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saving-goals")
@RequiredArgsConstructor
public class SavingGoalController {

    private final SavingGoalService savingGoalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavingGoalResponse create(@Valid @RequestBody SavingGoalRequest request) {
        return savingGoalService.create(request);
    }

    @GetMapping
    public List<SavingGoalResponse> getAllByCurrentUser() {
        return savingGoalService.getAllByCurrentUser();
    }

    @GetMapping("/{id}")
    public SavingGoalResponse getById(@PathVariable Long id) {
        return savingGoalService.getById(id);
    }

    @PatchMapping("/{id}/add-money")
    public SavingGoalResponse addMoney(
            @PathVariable Long id,
            @Valid @RequestBody AddMoneyRequest request
    ) {
        return savingGoalService.addMoney(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        savingGoalService.delete(id);
    }
}
