package com.ai.expense.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "transactions", schema = "transactions")
public class TransactionRecord {

    // 🔥 Enum phải public và KHỚP với PostgreSQL enum transactions.txn_type
    public enum TxnType {
        income,
        expense,
        transfer
    }

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;


    // ================================
    // 🔥 FIX LỖI ENUM CAST TẠI ĐÂY
    // ================================
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.ColumnTransformer(
            read = "type::text",
            write = "?::transactions.txn_type"   // 🔥 THÊM SCHEMA CHO ĐÚNG
    )
    @Column(name = "type", columnDefinition = "transactions.txn_type", nullable = false)
    private TxnType type;


    @Column(name = "occurred_at", nullable = false)
    private OffsetDateTime occurredAt;

    @Column(name = "currency", nullable = false)
    private String currency = "VND";

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amountMinor;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "account_id_to")
    private UUID accountIdTo;

    @Column(name = "note")
    private String note;


    // 🔥 LƯU JSONB THẬT SỰ
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extra", columnDefinition = "jsonb", nullable = false)
    private java.util.Map<String, Object> extra;


    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "member_id")
    private UUID memberId;


    // ============================
    // Auto timestamps
    // ============================
    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = com.ai.expense.util.TimeZoneUtil.nowOffsetDateTime();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (extra == null) extra = new java.util.HashMap<>();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}