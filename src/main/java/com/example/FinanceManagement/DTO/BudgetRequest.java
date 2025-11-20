package com.example.FinanceManagement.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class BudgetRequest {

    @NotNull(message = "Không được để trống")
    @Positive(message = "Hạn mức không được âm")
    private Double budgetLimit;
    @NotNull(message = "Không được để trống")
    private Integer categoryId;
    @NotNull(message = "Không được để trống")
    private Integer accountId;
}
