package com.ai.expense.model;

import jakarta.persistence.*;
import com.ai.expense.util.TimeZoneUtil;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
public class ChatSession {
    @Id
    private String sessionId; // Có thể là userId hoặc generated UUID
    @Column(columnDefinition = "timestamp with time zone")
    private OffsetDateTime createdAt;
    @Column(columnDefinition = "timestamp with time zone")
    private OffsetDateTime updatedAt;
    private boolean isCompleted;

    // Lưu trữ thông tin thu thập được trong phiên
    @ElementCollection
    @CollectionTable(name = "session_data", joinColumns = @JoinColumn(name = "session_id"))
    @MapKeyColumn(name = "data_key")
    @Column(name = "data_value")
    private Map<String, String> collectedData = new HashMap<>();

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public Map<String, String> getCollectedData() { return collectedData; }
    public void setCollectedData(Map<String, String> collectedData) { this.collectedData = collectedData; }

    @PrePersist
    protected void onCreate() {
        createdAt = TimeZoneUtil.nowOffsetDateTime();
        updatedAt = TimeZoneUtil.nowOffsetDateTime();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = TimeZoneUtil.nowOffsetDateTime();
    }
}