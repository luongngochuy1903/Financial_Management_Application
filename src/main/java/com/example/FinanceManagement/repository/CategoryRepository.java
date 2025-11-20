package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findAllByUserId(Integer id);
    Optional<Category> findByName(String name);
    Optional<Category> findById(Integer id);
}
