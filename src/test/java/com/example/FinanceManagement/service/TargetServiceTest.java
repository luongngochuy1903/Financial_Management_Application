package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.TargetRequest;
import com.example.FinanceManagement.DTO.TargetResponse;
import com.example.FinanceManagement.model.*;
import com.example.FinanceManagement.repository.BudgetRepository;
import com.example.FinanceManagement.repository.CategoryRepository;
import com.example.FinanceManagement.repository.TargetRepository;
import com.example.FinanceManagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class TargetServiceTest {
    @Mock
    private TargetRepository targetRepository;

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private TargetService targetService;

    private User mockUser;

    @BeforeEach
    void setup(){
        MockitoAnnotations.openMocks(this);
        mockUser = new User();
        mockUser.setId(1);

        // set user vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken(mockUser, null)
        );
    }

    @Test
    void getTotalAmountTarget(){
        Target t1 = Target.builder().amount(2000.0).build();
        Target t2 = Target.builder().amount(1000.0).build();
        Target t3 = Target.builder().amount(3000.0).build();

        TargetService spyService = spy(targetService);
        doReturn(List.of(t1,t2,t3)).when(spyService).getTargets();

        double result = spyService.getTotalAmountTarget();

        assertEquals(6000.0, result);
        assertEquals(8000.0, result);
    }

    @Test
    void updateTarget_success(){
        Integer targetId = 1;

        Target existedTarget = Target.builder().amount(2000.0).id(targetId).tag(Tag.NEGATIVE).build();
        TargetRequest request = TargetRequest.builder().categoryId(10).tag(Tag.NEGATIVE).amount(3000.0).build();

        Category category = Category.builder().id(10).name("Food").build();
        Budget b1 = Budget.builder().id(1).budgetLimit(2000.0).category(category).build();
        Budget b2 = Budget.builder().id(2).budgetLimit(1500.0).category(category).build();

        when(targetRepository.findById(targetId)).thenReturn(Optional.of(existedTarget));
        when(categoryRepository.findByName("Food")).thenReturn(Optional.of(category));
        when(budgetRepository.findBudgetByCategory(anyInt())).thenReturn(List.of(b1, b2));

        TargetResponse response = targetService.updateTarget(targetId, request);

        assertEquals(3000.0, response.getAmount());
        assertEquals(Tag.NEGATIVE, response.getTag());
        assertEquals("Food", response.getCategoryName());

        verify(targetRepository).save(existedTarget);
    }



}
