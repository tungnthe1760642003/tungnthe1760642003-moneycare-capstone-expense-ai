package com.ai.expense.repository;

import com.ai.expense.model.CategoryKind;
import com.ai.expense.model.EntityCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EntityCategoryRepository extends JpaRepository<EntityCategory, UUID> {

    @Query("""
        SELECT c FROM EntityCategory c
        WHERE 
            c.active = true
        AND (
                (:userId IS NOT NULL AND c.ownerUserId = :userId)
             OR (:guestId IS NOT NULL AND c.ownerGuestId = :guestId)
             OR (:householdId IS NOT NULL AND c.ownerHouseholdId = :householdId)
        )
        AND lower(c.name) LIKE lower(concat('%', :keyword, '%'))
    """)
    List<EntityCategory> searchEntityCategory(
            @Param("keyword") String keyword,
            @Param("userId") UUID userId,
            @Param("guestId") UUID guestId,
            @Param("householdId") UUID householdId
    );

    /**
     * Lấy danh sách categories theo kind (income/expense) và owner
     */
    @Query("""
        SELECT c FROM EntityCategory c
        WHERE c.active = true
        AND c.kind = :kind
        AND (
            (:userId IS NOT NULL AND c.ownerUserId = :userId)
            OR (:guestId IS NOT NULL AND c.ownerGuestId = :guestId)
        )
        ORDER BY c.name ASC
    """)
    List<EntityCategory> findByKindAndOwner(
            @Param("kind") CategoryKind kind,
            @Param("userId") UUID userId,
            @Param("guestId") UUID guestId
    );
}
