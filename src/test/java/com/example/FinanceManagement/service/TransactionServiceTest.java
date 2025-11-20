package com.example.FinanceManagement.service;

import com.example.FinanceManagement.model.Category;
import com.example.FinanceManagement.model.Tag;
import com.example.FinanceManagement.model.Transaction;
import com.example.FinanceManagement.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

public class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private Transaction createTransaction(Double amount, Tag tag, Integer categoryId, String categoryName) {
        Category category = Category.builder().id(categoryId).name(categoryName).build();
        return Transaction.builder()
                .amount(amount)
                .tag(tag)
                .category(category)
                .build();
    }

    @Test
    void getSpendSoFarThisMonthTest(){
        Transaction t1 = createTransaction(100.0, Tag.POSITIVE, 1, "Food");
        Transaction t2 = createTransaction(50.0, Tag.NEGATIVE, 2, "Shopping");
        Transaction t3 = createTransaction(200.0, Tag.POSITIVE, 1, "Food");

        TransactionService spyService = spy(transactionService);
        doReturn(List.of(t1,t2,t3)).when(spyService).getThisMonthTransaction();

        Double result = spyService.getSpendSoFarThisMonth();

        assertEquals(250.0, result);
    }

    @Test
    void testGetSpendByCategory() {
        Transaction t1 = createTransaction(100.0, Tag.POSITIVE, 1, "Food");
        Transaction t2 = createTransaction(50.0, Tag.NEGATIVE, 2, "Shopping");
        Transaction t3 = createTransaction(200.0, Tag.POSITIVE, 1, "Food");

        TransactionService spyService = spy(transactionService);
        doReturn(List.of(t1, t2, t3)).when(spyService).getThisMonthTransaction();

        Map<Integer, Double> result = spyService.getSpendByCategory();

        assertEquals(300.0, result.get(1));
        assertEquals(-50.0, result.get(2));
    }
}
