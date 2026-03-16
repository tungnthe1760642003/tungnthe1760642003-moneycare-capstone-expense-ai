package com.ai.expense.migration;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import com.ai.expense.util.TimeZoneUtil;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
public class MigrationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String version;
    private String description;
    private String checksum;
    private String status; // SUCCESS, FAILED
    private String errorMessage;
    @Column(columnDefinition = "timestamp with time zone")
    private OffsetDateTime executedAt;

    @PrePersist
    protected void onCreate() {
        if (executedAt == null) {
            executedAt = TimeZoneUtil.nowOffsetDateTime();
        }
    }

    // getters & setters
}
