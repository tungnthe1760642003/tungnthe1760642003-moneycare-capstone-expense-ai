package com.ai.expense.repository;

import com.ai.expense.model.TransactionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, UUID> {

    // Find by user
    List<TransactionRecord> findByOwnerUserIdOrderByOccurredAtDesc(UUID userId);
    Page<TransactionRecord> findByOwnerUserIdOrderByOccurredAtDesc(UUID userId, Pageable pageable);

    // Find by guest
    List<TransactionRecord> findByOwnerGuestIdOrderByOccurredAtDesc(UUID guestId);
    Page<TransactionRecord> findByOwnerGuestIdOrderByOccurredAtDesc(UUID guestId, Pageable pageable);

    // Find by date range (bao gồm cả transactions merged từ guest)
    @Query("SELECT t FROM TransactionRecord t WHERE t.ownerUserId = :userId " +
           "AND t.occurredAt BETWEEN :start AND :end ORDER BY t.occurredAt DESC")
    List<TransactionRecord> findByUserIdAndDateRange(
            @Param("userId") UUID userId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    // Find transactions có guestId (để FE biết cần lấy category từ guest)
    @Query("SELECT t FROM TransactionRecord t WHERE t.ownerUserId = :userId AND t.ownerGuestId IS NOT NULL ORDER BY t.occurredAt DESC")
    List<TransactionRecord> findMergedTransactionsWithGuestId(@Param("userId") UUID userId);

    // Find by category
    List<TransactionRecord> findByOwnerUserIdAndCategoryIdOrderByOccurredAtDesc(UUID userId, UUID categoryId);

    // Count by user
    long countByOwnerUserId(UUID userId);
    long countByOwnerGuestId(UUID guestId);

    // Merge guest transactions to user - chỉ merge những transactions chưa có userId (giữ guestId để reference category)
    @Modifying
    @Transactional
    @Query("UPDATE TransactionRecord t SET t.ownerUserId = :userId WHERE t.ownerGuestId = :guestId AND t.ownerUserId IS NULL")
    int updateOwnerFromGuestToUser(@Param("guestId") UUID guestId, @Param("userId") UUID userId);
}


