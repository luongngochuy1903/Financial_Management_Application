package com.example.FinanceManagement.service;

import com.example.FinanceManagement.exception.BadRequestException;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.utils.BeanUtilsHelper;
import com.example.FinanceManagement.model.*;
import com.example.FinanceManagement.repository.*;
import com.example.FinanceManagement.DTO.BudgetRequest;
import com.example.FinanceManagement.DTO.BudgetResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@Builder
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final TargetRepository targetRepository;

    // Lấy user hiện tại từ context
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    // Lấy tất cả Budget của user hiện tại
    @Cacheable(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<Budget> getBudgets() {
        var user = getCurrentUser();
        return budgetRepository.findByAccountUserId(user.getId());
    }

    // Tạo mới Budget
    @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public BudgetResponse createBudget(BudgetRequest budgetRequest) {
        Category category = categoryRepository.findById(budgetRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

        Account account = accountRepository.findById(budgetRequest.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));

        if(budgetRequest.getBudgetLimit() > account.getBalance()){
            throw new BadRequestException("Ngân sách không được vượt quá tài khoản");
        }
        if(!checkBudgetIfExistTarget(budgetRequest)){
            throw new BadRequestException(String.format("Hạn mức đang vượt quá mục tiêu cho mục %s ", category.getName()));
        }
        Budget budget = Budget.builder()
                .budgetLimit(budgetRequest.getBudgetLimit())
                .category(category)
                .account(account)
                .build();

        budgetRepository.save(budget);
        return BudgetResponse.from(budget);
    }

    // Cập nhật Budget
    @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public BudgetResponse updateBudget(Integer id, BudgetRequest budgetRequest) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Budget"));

        BeanUtils.copyProperties(budgetRequest, budget, BeanUtilsHelper.getNullPropertyNames(budgetRequest));

        Category category = categoryRepository.findById(budgetRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
        budget.setCategory(category);

        Account account = accountRepository.findById(budgetRequest.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));

        if(budgetRequest.getBudgetLimit() > account.getBalance()){
            throw new BadRequestException("Ngân sách không được vượt quá tài khoản");
        }
        else if(!checkBudgetIfExistTarget(budgetRequest)){
            throw new BadRequestException(String.format("Mục tiêu đang vượt quá hạn mức cho mục %s ", category.getName()));
        }
        else {
            budget.setBudgetLimit(budgetRequest.getBudgetLimit());
        }

        budgetRepository.save(budget);
        return BudgetResponse.from(budget);
    }

    // Xóa Budget
    @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public void deleteBudget(Integer id) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Budget"));
        budgetRepository.delete(budget);
    }

    //====================== LOGIC APPLICATION ========================
    public Double getBudgetLimitByUserId(){
        List<Budget> userBudgets = getBudgets();
        return userBudgets.stream()
                .mapToDouble(t -> t.getBudgetLimit())
                .sum();
    }

    public Map<Integer, Double> getBudgetByCategory(){
        List<Budget> userBudgets = getBudgets();
        return userBudgets.stream()
                .collect(Collectors.toMap(
                        key -> key.getCategory().getId(),
                        value -> value.getBudgetLimit(),
                        (old, news) -> old + news
                ));
    }

    public boolean checkBudgetIfExistTarget(BudgetRequest budgetRequest){
        var user = getCurrentUser();
        Target target = targetRepository.findTargetByCategory(user.getId(), budgetRequest.getCategoryId());
        if(budgetRequest.getBudgetLimit() <= target.getAmount()){
            return false;
        }
        return true;
    }
}
