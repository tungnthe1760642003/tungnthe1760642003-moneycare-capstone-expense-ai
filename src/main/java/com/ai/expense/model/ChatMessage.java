package com.ai.expense.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessage {
    private String sessionId;
    private String userMessage;
    private String botResponse;
    private boolean sessionCompleted;

    // Getters and Setters
}