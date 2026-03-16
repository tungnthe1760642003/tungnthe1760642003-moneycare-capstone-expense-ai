package com.ai.expense.service;

import com.ai.expense.model.TransactionRecord;
import com.ai.expense.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRecordRepository repo;

    // ============================================================
    // CREATE
    // ============================================================
    public TransactionRecord save(TransactionRecord record) {
        return repo.save(record);
    }

    // ============================================================
    // READ
    // ============================================================
    public Optional<TransactionRecord> findById(UUID id) {
        return repo.findById(id);
    }

    public List<TransactionRecord> findByUserId(UUID userId) {
        return repo.findByOwnerUserIdOrderByOccurredAtDesc(userId);
    }

    public Page<TransactionRecord> findByUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findByOwnerUserIdOrderByOccurredAtDesc(userId, pageable);
    }

    public List<TransactionRecord> findByGuestId(UUID guestId) {
        return repo.findByOwnerGuestIdOrderByOccurredAtDesc(guestId);
    }

    public List<TransactionRecord> findByUserIdAndDateRange(UUID userId, OffsetDateTime start, OffsetDateTime end) {
        return repo.findByUserIdAndDateRange(userId, start, end);
    }

    public List<TransactionRecord> findByUserIdAndCategory(UUID userId, UUID categoryId) {
        return repo.findByOwnerUserIdAndCategoryIdOrderByOccurredAtDesc(userId, categoryId);
    }

    // ============================================================
    // UPDATE
    // ============================================================
    @Transactional
    public Optional<TransactionRecord> update(UUID id, UUID ownerId, UpdateTransactionRequest req) {
        return repo.findById(id)
                .filter(tx -> isOwner(tx, ownerId))
                .map(tx -> {
                    // Update fields if provided
                    if (req.getType() != null) {
                        tx.setType(TransactionRecord.TxnType.valueOf(req.getType()));
                    }
                    if (req.getAmount() != null) {
                        tx.setAmountMinor(BigDecimal.valueOf(req.getAmount()));
                    }
                    if (req.getCategoryId() != null) {
                        tx.setCategoryId(req.getCategoryId());
                    }
                    if (req.getNote() != null) {
                        tx.setNote(req.getNote());
                    }
                    if (req.getOccurredAt() != null) {
                        tx.setOccurredAt(req.getOccurredAt());
                    }
                    if (req.getMemberId() != null) {
                        tx.setMemberId(req.getMemberId());
                    }
                    if (req.getCurrency() != null) {
                        tx.setCurrency(req.getCurrency());
                    }

                    log.info("✏️ Updated transaction: {}", id);
                    return repo.save(tx);
                });
    }

    // ============================================================
    // DELETE
    // ============================================================
    @Transactional
    public boolean delete(UUID id, UUID ownerId) {
        return repo.findById(id)
                .filter(tx -> isOwner(tx, ownerId))
                .map(tx -> {
                    repo.delete(tx);
                    log.info("🗑️ Deleted transaction: {}", id);
                    return true;
                })
                .orElse(false);
    }

    // ============================================================
    // MERGE GUEST TO USER
    // ============================================================
    @Transactional
    public int mergeGuestToUser(UUID guestId, UUID userId) {
        int count = repo.updateOwnerFromGuestToUser(guestId, userId);
        log.info("🔀 Merged {} transactions from guest {} to user {}", count, guestId, userId);
        return count;
    }

    // ============================================================
    // HELPER
    // ============================================================
    private boolean isOwner(TransactionRecord tx, UUID ownerId) {
        return (tx.getOwnerUserId() != null && tx.getOwnerUserId().equals(ownerId)) ||
               (tx.getOwnerGuestId() != null && tx.getOwnerGuestId().equals(ownerId));
    }

    // ============================================================
    // DTO for Update
    // ============================================================
    @lombok.Data
    public static class UpdateTransactionRequest {
        private String type;           // "expense" | "income" | "transfer"
        private Long amount;           // amount in minor (VND)
        private UUID categoryId;
        private String note;
        private OffsetDateTime occurredAt;
        private UUID memberId;
        private String currency;
    }
}
