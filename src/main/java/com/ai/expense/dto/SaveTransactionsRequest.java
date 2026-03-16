package com.ai.expense.dto;

import lombok.Data;

@Data
public class SaveTransactionsRequest {
    private TransactionData transactionData;
    private String guestId;
    private String userId;
}

