package com.example.FinanceManagement.service;

import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.model.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@Service
public class StatisticService {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final TargetService targetService;
    private final CategoryService categoryService;
    private final ExternalCRUDService externalCRUDService;

    public Double forecastFutureBalance(){
        LocalDate today = LocalDate.now();
        int remainingDays = today.lengthOfMonth() - today.getDayOfMonth();

        List<Transaction> thisMonthTransaction = transactionService.getThisMonthTransaction();
        double totalExpense = thisMonthTransaction.stream()
                .filter(t -> t.getTag() == Tag.NEGATIVE)
                .mapToDouble(t -> t.getAmount())
                .sum();

        double currentBalance = accountService.getBalance();
        double avgExpenseThisMonth = totalExpense/today.getDayOfMonth();

        double forecast = currentBalance - avgExpenseThisMonth * remainingDays;
        return Math.max(forecast,0);
    }

    public double currentSpendRate(){
        LocalDate today = LocalDate.now();
        Double spendSoFar = transactionService.getSpendSoFarThisMonth();
        return spendSoFar/today.lengthOfMonth();
    }

    public String alertExpense(){
        LocalDate today = LocalDate.now();
        double budgetLimit = budgetService.getBudgetLimitByUserId();
        if(budgetLimit == 0.0){
            return "Không tìm thấy Label";
        }
        double allowedRate = budgetLimit/today.lengthOfMonth();
        double currentRate = currentSpendRate();
        if(currentRate > allowedRate){
            Double rate = (double) Math.round((currentRate - allowedRate)*10.0/10.0);
            return String.format("Bạn đang chi tiêu vượt %,.1fđ so với kế hoạch tháng này", rate);
        }
        else{
            Double rate = (double) Math.round((allowedRate - currentRate)*10.0/10.0);
            return String.format("Bạn đang chi tiêu trong kế hoạch %,.1fđ tháng này", rate);
        }
    }

    public String alertTarget(){
        double amountTarget = targetService.getTotalAmountTarget();
        double amountBalance = accountService.getBalance();

        if (amountTarget > amountBalance){
            Double difference = (double) Math.round((amountTarget - amountBalance)*10.0/10.0);
            return String.format("Các mục tiêu đề ra đang vượt quá tài khoản %,.1fđ", difference);
        }
        return "";
    }

    public Map<String, String> getRebalancingBudget(){
        Map<Integer, Double> budgetByCategory = budgetService.getBudgetByCategory();
        Map<Integer, Double> spendByCategory = transactionService.getSpendByCategory();

        Map<String, Double> result = new HashMap<>();
        budgetByCategory.forEach((categoryId, budgetLimit) -> {
            double spend = spendByCategory.getOrDefault(categoryId, 0.0);
            double remain = budgetLimit + spend;
            Category category = categoryService.findCategoryById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy label"));
            result.put(category.getName(), remain);
        });
        Map<String, String> messageResult = new HashMap<>();
        result.forEach((categoryName, remain) -> {
            if(remain >= 0){
                messageResult.put(categoryName, String.format("Bạn đang có mức dương %,.1fđ ở %s", remain, categoryName));
            }
            else{
                messageResult.put(categoryName, String.format("Bạn đang có mức âm %,.1fđ ở %s", remain, categoryName));
            }
        });
        return messageResult;
    }

    public Map<String, String> targetRankAlert(){
        int targetReach = 0;
        int index = 0;
        List<TargetRank> myTargetRank = externalCRUDService.getAllTargetRank();
        Map<String, String> result = new HashMap<>();
        double balance = accountService.getBalance();
        double currentRate = currentSpendRate();
        double temp = 0;
        double totalTargetAmount = targetService.getTotalAmountTarget();
        for(int i = 0; i < myTargetRank.size(); i++){
            if(myTargetRank.get(i).getTarget().getAmount() <= balance - temp){
                targetReach = targetReach + 1;
                temp = myTargetRank.get(i).getTarget().getAmount();
            }
            else{
                break;
            }
            index = i;
        }
        if(targetReach == 0){
            result.put("targetReach", "Chưa đạt đến target nào");
        }
        else{
            result.put("targetReach", String.format("Đã đạt đến target: %s", myTargetRank.get(index).getTarget().getCategory().getName()));
        }

        if((currentRate*30) < totalTargetAmount){
            result.put("total", String.format("Với tốc độ chi tiêu 1 ngày là %,.1fđ bạn sẽ không kịp hoàn thành tất cả mục tiêu, bạn cần điều chỉnh mức thu chi đến %s", currentRate, (totalTargetAmount/30)));
        }
        return result;
    }
}
