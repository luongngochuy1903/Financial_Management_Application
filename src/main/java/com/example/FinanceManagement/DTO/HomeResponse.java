package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.service.AccountService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
public class HomeResponse {
    private Integer userId;
    private List<AccountResponse> accountResponseList;
    private Double forecastFutureBalance;
    private Double currentSpendRate;
}
