package com.ai.expense.repository;

import com.ai.expense.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    @Query("""
        SELECT c FROM Category c
        WHERE 
            (
                (:userId is not null AND c.ownerUserId = :userId)
                OR (:guestId is not null AND c.ownerGuestId = :guestId)
            )
        AND lower(c.name) LIKE lower(concat('%', :keyword, '%'))
    """)
    List<Category> searchCategory(
            @Param("keyword") String keyword,
            @Param("userId") UUID ownerUserId,
            @Param("guestId") UUID ownerGuestId
    );
}
