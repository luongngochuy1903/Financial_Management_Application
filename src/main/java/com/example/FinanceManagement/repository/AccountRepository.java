package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Integer> {
    List<Account> findAllByUserId(Integer id);

}
