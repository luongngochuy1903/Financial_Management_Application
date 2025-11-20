package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.CategoryRequest;
import com.example.FinanceManagement.DTO.CategoryResponse;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.exception.UnauthorizedException;
import com.example.FinanceManagement.model.Account;
import com.example.FinanceManagement.model.Category;
import com.example.FinanceManagement.model.User;
import com.example.FinanceManagement.repository.AccountRepository;
import com.example.FinanceManagement.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;

    private User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    @Cacheable(value = "CATEGORY_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<Category> getCategoryList(){
        var UserId = getCurrentUser().getId();
        return categoryRepository.findAllByUserId(UserId);
    }

    @Caching(evict = {
            @CacheEvict(value = "CATEGORY_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public CategoryResponse createCategory(CategoryRequest categoryRequest){
        Category category = Category.builder()
                .user(getCurrentUser())
                .name(categoryRequest.getName())
                .build();

        categoryRepository.save(category);
        return CategoryResponse.builder()
                .name(category.getName()).id(category.getId()).build();
    }

    @Caching(evict = {
            @CacheEvict(value = "CATEGORY_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public CategoryResponse updateCategory(Integer id, CategoryRequest categoryRequest){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Label"));

        category.setName(categoryRequest.getName());

        categoryRepository.save(category);
        return CategoryResponse.builder().id(category.getId()).name(category.getName()).build();
    }

    @Caching(evict = {
            @CacheEvict(value = "CATEGORY_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public void deleteCategory(Integer id){
        var category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Label"));
        categoryRepository.delete(category);
    }

    //========================LOGIC APPLICATION ===========================
    public Optional<Category> findCategoryById(Integer id){
        return categoryRepository.findById(id);
    }
}
