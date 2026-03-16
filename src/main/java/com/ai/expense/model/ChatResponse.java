package com.ai.expense.model;

import java.util.Map;

public class ChatResponse {
    private String sessionId;
    private String botResponse;
    private boolean sessionCompleted;
    private Map<String, String> collectedData; // Thêm field để xem dữ liệu đã thu thập

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getBotResponse() { return botResponse; }
    public void setBotResponse(String botResponse) { this.botResponse = botResponse; }
    public boolean isSessionCompleted() { return sessionCompleted; }
    public void setSessionCompleted(boolean sessionCompleted) { this.sessionCompleted = sessionCompleted; }
    public Map<String, String> getCollectedData() { return collectedData; }
    public void setCollectedData(Map<String, String> collectedData) { this.collectedData = collectedData; }
}

