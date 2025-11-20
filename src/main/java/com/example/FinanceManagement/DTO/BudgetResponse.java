package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.Budget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class BudgetResponse {
    private Integer id;
    private Double budgetLimit;
    private Integer categoryId;
    private String categoryName;
    private Integer accountId;
    private String accountName;

    public static BudgetResponse from(Budget budget) {
        return BudgetResponse.builder()
                .id(budget.getId())
                .budgetLimit(budget.getBudgetLimit())
                .categoryId(budget.getCategory().getId())
                .categoryName(budget.getCategory().getName())
                .accountId(budget.getAccount().getId())
                .accountName(budget.getAccount().getName())
                .build();
    }
}
