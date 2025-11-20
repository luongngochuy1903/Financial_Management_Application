package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.Category;
import com.example.FinanceManagement.model.Target;
import com.example.FinanceManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TargetRepository extends JpaRepository<Target, Integer> {
    public List<Target> findByUserId(Integer userId);

    @Query("""
            SELECT t from Target t
                WHERE t.user.id = :id
                AND t.category.id = :categoryId
            """)
    public Target findTargetByCategory(@Param("id") Integer id, @Param("categoryId") Integer categoryId);
}
