package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.TransactionRequest;
import com.ziyo.finance.dto.response.TransactionResponse;
import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.Transaction;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.enums.TransactionType;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.exception.ResourceNotFoundException;
import com.ziyo.finance.repository.CategoryRepository;
import com.ziyo.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public TransactionResponse create(TransactionRequest request){
        User user = currentUserService.getCurrentUser();

        Category category=categoryRepository.findByIdAndUser(request.categoryId(),user)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));

        if (category.getType() !=request.type()){
            throw new BadRequestException("Transaction type must match category type");
        }

        Transaction transaction=Transaction.builder()
                .amount(request.amount())
                .description(request.description())
                .type(request.type())
                .transactionDate(request.transactionDate())
                .category(category)
                .user(user)
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToResponse(savedTransaction);
    }
    public List<TransactionResponse> getAllByCurrentUser(){
        User user = currentUserService.getCurrentUser();

        return transactionRepository.findAllByUserOrderByTransactionDateDesc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TransactionResponse getById(Long id){
        User user = currentUserService.getCurrentUser();

        Transaction transaction=transactionRepository.findByIdAndUser(id,user)
                .orElseThrow(()-> new ResourceNotFoundException("Transaction not found"));

        return mapToResponse(transaction);
    }
    public TransactionResponse update(Long id,TransactionRequest request){
        User user = currentUserService.getCurrentUser();

        Transaction transaction=transactionRepository.findByIdAndUser(id,user)
                .orElseThrow(()-> new ResourceNotFoundException("Transaction not found"));

        Category category=categoryRepository.findByIdAndUser(request.categoryId(),user)
                .orElseThrow(()->new ResourceNotFoundException("Category not found"));

        if (category.getType() != request.type()){
            throw new BadRequestException("Transaction type must match the category type");
        }
        transaction.setAmount(request.amount());
        transaction.setDescription(request.description());
        transaction.setType(request.type());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setCategory(category);

        Transaction updatedTransaction=transactionRepository.save(transaction);
        return mapToResponse(updatedTransaction);
    }
    public void delete(Long id){
        User user = currentUserService.getCurrentUser();

        Transaction transaction=transactionRepository.findByIdAndUser(id,user)
                .orElseThrow(()-> new ResourceNotFoundException("Transaction not found"));
        transactionRepository.delete(transaction);
    }

    private TransactionResponse mapToResponse(Transaction transaction){
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getType(),
                transaction.getTransactionDate(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getUser().getId(),
                transaction.getCreatedAt()
        );
    }

    public List<TransactionResponse> filter(
            TransactionType type,
            Long categoryId,
            LocalDate from,
            LocalDate to
    ){
        User user = currentUserService.getCurrentUser();

        if (from != null && to != null && from.isAfter(to)){
            throw new BadRequestException("From data cannot be  after to date");
        }
        return transactionRepository.filterTransactions(user,type,categoryId,from,to)
                .stream()
                .map(this::mapToResponse)
                .toList();
        }
    }

