package com.example.FinanceManagement.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Data
public class NotificationService {
    private final BudgetService budgetService;
    private final TransactionService transactionService;
    private final AccountService accountService;
}
