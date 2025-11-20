package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.Tag;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class TargetRequest {
    @NotNull(message = "Không được để trống")
    private Integer categoryId;
    @NotNull(message = "Không được để trống")
    private Tag tag;
    @NotNull(message = "Không được để trống")
    @Positive(message = "Mục tiêu không được âm")
    private Double amount;
}
