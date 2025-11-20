package com.example.FinanceManagement.service;

import com.example.FinanceManagement.model.*;
import com.example.FinanceManagement.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class StatisticServiceTest {

    @Mock
    private TransactionService transactionService;

    @Mock
    private AccountService accountService;

    @Mock
    private BudgetService budgetService;

    @Mock
    private TargetService targetService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private ExternalCRUDService externalCRUDService;

    @InjectMocks
    private StatisticService statisticService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testForecastFutureBalance() {
        // giả lập transactions
        Transaction t1 = Transaction.builder().amount(300.0).tag(Tag.NEGATIVE).build();
        Transaction t2 = Transaction.builder().amount(200.0).tag(Tag.NEGATIVE).build();

        when(transactionService.getThisMonthTransaction()).thenReturn(List.of(t1, t2));
        when(accountService.getBalance()).thenReturn(1000.0);

        Double forecast = statisticService.forecastFutureBalance();

        assertTrue(forecast <= 1000.0);
    }

    @Test
    void testCurrentSpendRate() {
        when(transactionService.getSpendSoFarThisMonth()).thenReturn(300.0);

        double rate = statisticService.currentSpendRate();

        assertTrue(rate > 0);
    }

    @Test
    void testAlertExpense() {
        String categoryName = "Food";
        when(budgetService.getBudgetLimitByUserId()).thenReturn(300.0);
        when(transactionService.getSpendSoFarThisMonth()).thenReturn(200.0);

        String message = statisticService.alertExpense();

        assertTrue(message.contains("chi tiêu"));
    }

    @Test
    void testAlertTarget() {
        when(targetService.getTotalAmountTarget()).thenReturn(500.0);
        when(accountService.getBalance()).thenReturn(400.0);

        String message = statisticService.alertTarget();

        assertTrue(message.contains("vượt quá tài khoản"));
    }

    @Test
    void testGetRebalancingBudget() {
        when(budgetService.getBudgetByCategory()).thenReturn(Map.of(1, 500.0));
        when(transactionService.getSpendByCategory()).thenReturn(Map.of(1, 200.0));
        Category category = Category.builder().id(1).name("Food").build();
        when(categoryService.findCategoryById(1)).thenReturn(Optional.of(category));

        Map<String, String> result = statisticService.getRebalancingBudget();

        assertTrue(result.containsKey("Food"));
        assertTrue(result.get("Food").contains("dương"));
    }

    @Test
    void testTargetRankAlert() {
        Target t1 = Target.builder().amount(100.0)
                .category(Category.builder().id(1).name("Food").build())
                .build();

        Target t2 = Target.builder().amount(200.0)
                .category(Category.builder().id(2).name("Shopping").build())
                .build();

        when(targetService.getTargets()).thenReturn(List.of(t1, t2));
        when(accountService.getBalance()).thenReturn(150.0);
        when(transactionService.getSpendSoFarThisMonth()).thenReturn(10.0);
        when(targetService.getTotalAmountTarget()).thenReturn(300.0);

        Map<String, String> result = statisticService.targetRankAlert();

        assertTrue(result.containsKey("targetReach"));
        assertTrue(result.containsKey("total"));
    }

}


