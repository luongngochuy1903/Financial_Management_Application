package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AccountResponse {
    private String username;
    private String name;
    private Integer accountId;
    private Double balance;
}
