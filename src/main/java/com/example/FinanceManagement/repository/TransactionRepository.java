package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.Category;
import com.example.FinanceManagement.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    List<Transaction> findByAccountUserId(Integer id);
    List<Transaction> findByAccountId(Integer id);

    @Query("""
            SELECT t FROM Transaction t
                WHERE t.account.user.id = :userId
                AND MONTH(t.dateCreate) = MONTH(CURRENT_DATE)
                AND YEAR(t.dateCreate) = YEAR(CURRENT_DATE)
            """)
    List<Transaction> findAllByDateCreate(@Param("userId") Integer id);
}
