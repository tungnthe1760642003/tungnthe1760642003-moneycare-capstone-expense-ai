package com.ai.expense.model;

import jakarta.persistence.*;
import lombok.*;
import com.ai.expense.util.TimeZoneUtil;

import java.time.OffsetDateTime;
import java.util.UUID;
@Entity
@Table(name = "categories", schema = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "kind", nullable = false, length = 255)
    private String kind;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "icon")
    private String icon;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        OffsetDateTime now = TimeZoneUtil.nowOffsetDateTime();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = TimeZoneUtil.nowOffsetDateTime();
    }
}
