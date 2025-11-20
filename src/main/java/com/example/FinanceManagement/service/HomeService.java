package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.AccountResponse;
import com.example.FinanceManagement.DTO.HomeResponse;
import com.example.FinanceManagement.model.Account;
import com.example.FinanceManagement.model.User;
import com.example.FinanceManagement.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@Service
public class HomeService {
    private final AccountService accountService;
    private final StatisticService statisticService;

    private User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public HomeResponse getHomePage(){
        var user = getCurrentUser();
        List<AccountResponse> myAccount = accountService.getAccountList();
        Double futureBalance = statisticService.forecastFutureBalance();
        Double spendRate = statisticService.currentSpendRate();

        return HomeResponse.builder()
                .userId(user.getId())
                .accountResponseList(myAccount)
                .forecastFutureBalance(futureBalance)
                .currentSpendRate(spendRate)
                .build();
    }

}
