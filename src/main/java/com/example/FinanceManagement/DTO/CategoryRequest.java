package com.example.FinanceManagement.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class CategoryRequest {
    @NotNull(message = "Không được để trống")
    private String name;
}
