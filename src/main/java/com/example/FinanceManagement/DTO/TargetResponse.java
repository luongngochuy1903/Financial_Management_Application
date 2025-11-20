package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.Target;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TargetResponse {
    private Integer id;
    private Integer categoryId;
    private String categoryName;
    private String tag;
    private Double amount;

    public static TargetResponse from(Target target) {
        return TargetResponse.builder()
                .id(target.getId())
                .categoryId(target.getCategory().getId())
                .categoryName(target.getCategory().getName())
                .tag(target.getTag().name())
                .amount(target.getAmount())
                .build();
    }
}
