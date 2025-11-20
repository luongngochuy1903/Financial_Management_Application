package com.example.FinanceManagement.DTO;

import com.example.FinanceManagement.model.Tag;
import com.example.FinanceManagement.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class TransactionResponse {
    private Integer id;
    private String name;
    private Double amount;
    private String note;
    private Tag tag;
    private Integer categoryId;
    private String categoryName;
    private Integer accountId;
    private String accountName;

    public static TransactionResponse from(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .name(transaction.getName())
                .amount(transaction.getAmount())
                .note(transaction.getNote())
                .tag(transaction.getTag())
                .categoryId(transaction.getCategory().getId())
                .categoryName(transaction.getCategory().getName())
                .accountId(transaction.getAccount().getId())
                .accountName(transaction.getAccount().getName())
                .build();
    }
}
