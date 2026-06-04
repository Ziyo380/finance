package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.CategoryRequest;
import com.ziyo.finance.dto.response.CategoryResponse;
import com.ziyo.finance.entity.Category;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.exception.ResourceNotFoundException;
import com.ziyo.finance.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public CategoryResponse create(CategoryRequest request){
        User user = currentUserService.getCurrentUser();
        if (categoryRepository.existsByNameAndTypeAndUser(request.name(), request.type(), user)){
            throw new BadRequestException("Category already exists for this  user");
        }
        Category category=Category.builder()
                .name(request.name())
                .type(request.type())
                .user(user)
                .build();
        Category savedCategory=categoryRepository.save(category);
        return mapToResponse(savedCategory);
    }
    public List<CategoryResponse> getAllByCurrentUser(){
        User user = currentUserService.getCurrentUser();
        return categoryRepository.findAllByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public CategoryResponse getById(Long id){
        User user = currentUserService.getCurrentUser();
        Category category=categoryRepository.findByIdAndUser(id,user)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));
        return mapToResponse(category);
    }
    public CategoryResponse update(Long id,CategoryRequest request){
        User user = currentUserService.getCurrentUser();
        Category category=categoryRepository.findByIdAndUser(id,user)
                .orElseThrow(()->new ResourceNotFoundException("Category not found"));
        category.setName(request.name());
        category.setType(request.type());

        Category updatedCategory=categoryRepository.save(category);
        return mapToResponse(updatedCategory);
    }
    public void delete(Long id){
        User user = currentUserService.getCurrentUser();

        Category category=categoryRepository.findByIdAndUser(id,user)
                .orElseThrow(()->new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);

    }

    private CategoryResponse mapToResponse(Category category){
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.getUser().getId(),
                category.getCreatedAt()
        );
    }
}
