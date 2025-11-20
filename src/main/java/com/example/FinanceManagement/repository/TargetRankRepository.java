package com.example.FinanceManagement.repository;

import com.example.FinanceManagement.model.TargetRank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TargetRankRepository extends JpaRepository<TargetRank, Integer> {
    public List<TargetRank> findByUserId(Integer userId);
}
