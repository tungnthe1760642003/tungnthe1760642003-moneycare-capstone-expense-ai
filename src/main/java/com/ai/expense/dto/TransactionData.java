package com.ai.expense.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TransactionData {
    
    private List<Transaction> transactions;
    private Summary summary;
    private Emotion emotion;
    
    @Data
    public static class Transaction {
        @JsonProperty("transaction_type")
        private String transactionType;
        
        @JsonProperty("category_id")
        private String categoryId;
        
        @JsonProperty("category_name")
        private String categoryName;
        
        private Double amount;
        private String currency;
        private String description;
        
        @JsonProperty("transaction_date")
        private String transactionDate;
        
        @JsonProperty("member_id")
        private String memberId;
        
        @JsonProperty("display_name")
        private String displayName;
        
        private Double confidence;
    }
    
    @Data
    public static class Summary {
        @JsonProperty("total_expense")
        private Double totalExpense;
        
        @JsonProperty("total_income")
        private Double totalIncome;
    }
    
    @Data
    public static class Emotion {
        private String label;
        private Double intensity;
    }
}

