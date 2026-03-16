package com.ai.expense.model;

public class ChatRequest {
    private String sessionId;
    private String message;
    private String guestId;
    private String userId;

    // Constructors
    public ChatRequest() {}

    public ChatRequest(String sessionId, String message) {
        this.sessionId = sessionId;
        this.message = message;
    }

    public ChatRequest(String sessionId, String message, String guestId, String userId) {
        this.sessionId = sessionId;
        this.message = message;
        this.guestId = guestId;
        this.userId = userId;
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}