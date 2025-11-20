package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.Budget;
import com.example.FinanceManagement.model.Target;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Integer> {
    public List<Budget> findByAccountUserId(Integer id);
    @Query("""
            SELECT t from Budget t
                WHERE t.account.user.id = :id
            """)
    public List<Budget> findBudgetByCategory(@Param("id") Integer id);
}
