package com.ai.expense.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "members")
public class Member {

    @Id
    @Column(name = "member_id")
    private UUID memberId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "guest_id")
    private UUID guestId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "relation")
    private String relation;

    @Column(name = "birth_date")
    private OffsetDateTime birthDate;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "note")
    private String note;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
