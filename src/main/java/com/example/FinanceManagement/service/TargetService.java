package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.TargetRequest;
import com.example.FinanceManagement.DTO.TargetResponse;
import com.example.FinanceManagement.exception.BadRequestException;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.utils.BeanUtilsHelper;
import com.example.FinanceManagement.model.*;
import com.example.FinanceManagement.repository.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class TargetService {

    private final TargetRepository targetRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    @Cacheable(value = "TARGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<Target> getTargets() {
        var user = getCurrentUser();
        return targetRepository.findByUserId(user.getId());
    }

    @Caching(evict = {
            @CacheEvict(value = "TARGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
    })
    public TargetResponse createTarget(TargetRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

        User user = getCurrentUser();
        if(!checkTargetIfBudgetExist(request)){
            throw new BadRequestException(String.format("Mục tiêu đang vượt quá hạn mức cho mục %s ", category.getName()));
        }
        Target target = Target.builder()
                .category(category)
                .tag(request.getTag())
                .amount(request.getAmount())
                .user(user)
                .build();

        targetRepository.save(target);
        return TargetResponse.from(target);
    }

    @Caching(evict = {
            @CacheEvict(value = "TARGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
    })
    public TargetResponse updateTarget(Integer id, TargetRequest request) {
        Target target = targetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mục tiêu"));

        BeanUtils.copyProperties(request, target, BeanUtilsHelper.getNullPropertyNames(request));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy label"));
        target.setCategory(category);

        if (request.getTag() != null) {
            target.setTag(request.getTag());
        }


        if (request.getAmount() != null) {
            target.setAmount(request.getAmount());
        }

        if(!checkTargetIfBudgetExist(request)){
            throw new BadRequestException(String.format("Mục tiêu đang vượt quá hạn mức cho mục %s ", category.getName()));
        }

        targetRepository.save(target);
        return TargetResponse.from(target);
    }

    @Caching(evict = {
            @CacheEvict(value = "TARGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
    })
    public void deleteTarget(Integer id) {
        Target target = targetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mục tiêu"));
        targetRepository.delete(target);
    }

    //===================== LOGIC APPLICATION =======================
    public double getTotalAmountTarget(){
        List<Target> allTarget = getTargets();
        return allTarget.stream()
                .mapToDouble(t -> t.getAmount())
                .sum();
    }

    public boolean checkTargetIfBudgetExist(TargetRequest targetRequest){
        var user = getCurrentUser();
        List<Budget> budget = budgetRepository.findBudgetByCategory(user.getId());
        double checkValue = budget.stream()
                .mapToDouble(t -> t.getBudgetLimit())
                .sum();
        if(targetRequest.getAmount() > checkValue){
            return false;
        }
        return true;
    }
}
