package com.ai.expense.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.ai.expense.util.TimeZoneUtil;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "ai_prompts")
public class AiPrompt {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "code", nullable = false)
    private String code;
    
    @Column(name = "intent_code")
    private String intentCode;
    
    @Column(name = "kind", nullable = false)
    private String kind;
    
    @Column(name = "system_prompt", nullable = false, columnDefinition = "TEXT")
    private String systemPrompt;
    
    @Column(name = "user_template", nullable = false, columnDefinition = "TEXT")
    private String userTemplate;
    
    @Column(name = "model")
    private String model = "gpt-4o-mini";
    
    @Column(name = "temperature", precision = 3, scale = 2)
    private BigDecimal temperature = BigDecimal.valueOf(0.2);
    
    @Column(name = "top_p", precision = 3, scale = 2)
    private BigDecimal topP = BigDecimal.ONE;
    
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
