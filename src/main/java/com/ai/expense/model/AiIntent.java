package com.ai.expense.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.ai.expense.util.TimeZoneUtil;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "ai_intents")
public class AiIntent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "intent_group", nullable = false)
    private String intentGroup;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at", columnDefinition = "timestamp with time zone")
    private OffsetDateTime createdAt;
    
    @Column(name = "updated_at", columnDefinition = "timestamp with time zone")
    private OffsetDateTime updatedAt;
    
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
