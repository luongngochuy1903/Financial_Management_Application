package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
public class TransactionRequest {
    private String name;
    private Double amount;
    private String note;
    private Tag tag;
    private Integer categoryId;
    private Integer accountId;
}
