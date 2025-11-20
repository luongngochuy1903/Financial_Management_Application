package com.example.FinanceManagement.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class TargetRankDTO {
    private String targetName;
    private Integer rank;
}
