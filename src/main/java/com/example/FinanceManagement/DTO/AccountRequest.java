package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.User;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AccountRequest {
    @NotNull(message = "Tên tài khoản không được để trống")
    private String name;

    @NotNull(message = "Tài khoản không được để trống")
    @Positive(message = "Số dư lớn hơn 0")
    private Double balance;
}
