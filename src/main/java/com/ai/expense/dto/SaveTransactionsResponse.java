package com.ai.expense.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaveTransactionsResponse {
    private Boolean success;
    private String message;
    private Integer savedCount;
    private List<Map<String, Object>> transactions;
}

