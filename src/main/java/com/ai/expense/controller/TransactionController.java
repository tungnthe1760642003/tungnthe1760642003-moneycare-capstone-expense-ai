package com.ai.expense.controller;

import com.ai.expense.dto.SaveTransactionsRequest;
import com.ai.expense.dto.SaveTransactionsResponse;
import com.ai.expense.dto.TransactionData;
import com.ai.expense.model.CategoryKind;
import com.ai.expense.model.EntityCategory;
import com.ai.expense.model.TransactionRecord;
import com.ai.expense.repository.EntityCategoryRepository;
import com.ai.expense.repository.MemberRepository;
//import com.ai.expense.service.TransactionExtractionService;
import com.ai.expense.service.TransactionProcessingService;
import com.ai.expense.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    //private final TransactionExtractionService extractionService;
    private final TransactionProcessingService processingService;
    private final TransactionService transactionService;
    private final MemberRepository memberRepository;
    private final EntityCategoryRepository entityCategoryRepository;

//    @PostMapping("/extract")
//    public ResponseEntity<TransactionData> extract(@RequestBody SaveTransactionsRequest req) throws Exception {
//        TransactionData result = extractionService.extract(
//                req.getTransactionData().getEmotion().getLabel(), // message (FE phải truyền đúng)
//                null,
//                null
//        );
//        return ResponseEntity.ok(result);
//    }
    @PostMapping("/save")
    public ResponseEntity<SaveTransactionsResponse> save(@RequestBody SaveTransactionsRequest req) {

        System.out.println("🟦 [Expense Save] Incoming request:");
        System.out.println("   guestId = " + req.getGuestId());
        System.out.println("   userId  = " + req.getUserId());
        System.out.println("   transactionData = " + req.getTransactionData());

        // 🟡 Lấy list từ AI
        List<TransactionData.Transaction> txns = req.getTransactionData().getTransactions();
        if (txns == null || txns.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new SaveTransactionsResponse(false, "No transactions found", 0, null)
            );
        }

        // 🟢 Gọi service saveAll
        List<TransactionRecord> savedList = processingService.saveAll(
                txns,
                req.getGuestId(),
                req.getUserId()
        );

        // 🟣 Build response
        List<Map<String, Object>> responses = savedList.stream().map(tx -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", tx.getId());
            item.put("date", tx.getOccurredAt().toLocalDate().toString());
            item.put("type", tx.getType().name());
            item.put("amountMinor", tx.getAmountMinor());
            item.put("currency", tx.getCurrency());
            item.put("note", tx.getNote());
            item.put("categoryId", tx.getCategoryId());
            item.put("memberId", tx.getMemberId());
            // Thêm ownerGuestId để FE biết transaction này từ guest
            item.put("ownerGuestId", tx.getOwnerGuestId());

            // category name from entity_categories
            if (tx.getCategoryId() != null) {
                entityCategoryRepository.findById(tx.getCategoryId())
                        .ifPresent(cat -> item.put("categoryName", cat.getName()));
            }

            // member
            if (tx.getMemberId() != null) {
                memberRepository.findById(tx.getMemberId())
                        .ifPresent(m -> item.put("memberName", m.getDisplayName()));
            }

            return item;
        }).collect(Collectors.toList());

        SaveTransactionsResponse res = new SaveTransactionsResponse();
        res.setSuccess(true);
        res.setMessage("Saved");
        res.setSavedCount(savedList.size());
        res.setTransactions(responses);

        log.info("🟦 [Expense Save] RESPONSE: {}", res);
        return ResponseEntity.ok(res);
    }

    // ============================================================
    // GET - Lấy danh sách categories theo kind (income/expense)
    // FE gọi để hiển thị dropdown khi CRUD transaction
    // ============================================================
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategoriesByKind(
            @RequestParam(required = true) String kind,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String guestId
    ) {
        // Validate kind
        CategoryKind categoryKind;
        try {
            categoryKind = CategoryKind.valueOf(kind.toLowerCase());
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Invalid kind. Must be 'income', 'expense', or 'transfer'");
            return ResponseEntity.badRequest().body(error);
        }

        UUID userUuid = safeUuid(userId);
        UUID guestUuid = safeUuid(guestId);

        if (userUuid == null && guestUuid == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "userId or guestId is required");
            return ResponseEntity.badRequest().body(error);
        }

        List<EntityCategory> categories = entityCategoryRepository.findByKindAndOwner(
                categoryKind, userUuid, guestUuid
        );

        List<Map<String, Object>> result = categories.stream().map(cat -> {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryId", cat.getCategoryId());
            item.put("code", cat.getCode());
            item.put("name", cat.getName());
            item.put("kind", cat.getKind().name());
            item.put("icon", cat.getIcon());
            item.put("color", cat.getColor());
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("kind", kind);
        response.put("categories", result);
        response.put("totalItems", result.size());

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // GET - Lấy transaction theo ID
    // ============================================================
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable UUID id) {
        return transactionService.findById(id)
                .map(tx -> {
                    Map<String, Object> response = buildTransactionResponse(tx);
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================================================
    // GET - Lấy danh sách transactions của user (có phân trang)
    // ============================================================
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getByUserId(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageResult = transactionService.findByUserId(userId, page, size);

        List<Map<String, Object>> transactions = pageResult.getContent().stream()
                .map(this::buildTransactionResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("transactions", transactions);
        response.put("currentPage", pageResult.getNumber());
        response.put("totalPages", pageResult.getTotalPages());
        response.put("totalItems", pageResult.getTotalElements());
        response.put("hasNext", pageResult.hasNext());

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // GET - Lấy danh sách transactions của guest
    // ============================================================
    @GetMapping("/guest/{guestId}")
    public ResponseEntity<Map<String, Object>> getByGuestId(@PathVariable UUID guestId) {
        List<TransactionRecord> transactions = transactionService.findByGuestId(guestId);

        List<Map<String, Object>> result = transactions.stream()
                .map(this::buildTransactionResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("transactions", result);
        response.put("totalItems", result.size());

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // PUT - Cập nhật transaction
    // ============================================================
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Owner-Id", required = true) String ownerIdHeader,
            @RequestBody TransactionService.UpdateTransactionRequest req
    ) {
        UUID ownerId = UUID.fromString(ownerIdHeader);

        return transactionService.update(id, ownerId, req)
                .map(tx -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("message", "Transaction updated successfully");
                    response.put("transaction", buildTransactionResponse(tx));
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> error = new HashMap<>();
                    error.put("success", false);
                    error.put("message", "Transaction not found or you don't have permission");
                    return ResponseEntity.status(404).body(error);
                });
    }

    // ============================================================
    // DELETE - Xóa transaction
    // ============================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Owner-Id", required = true) String ownerIdHeader
    ) {
        UUID ownerId = UUID.fromString(ownerIdHeader);

        boolean deleted = transactionService.delete(id, ownerId);

        Map<String, Object> response = new HashMap<>();
        if (deleted) {
            response.put("success", true);
            response.put("message", "Transaction deleted successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Transaction not found or you don't have permission");
            return ResponseEntity.status(404).body(response);
        }
    }

    // ============================================================
    // POST - Merge guest transactions to user
    // ============================================================
    @PostMapping("/merge-guest-to-user")
    public ResponseEntity<Map<String, Object>> mergeGuestToUser(
            @RequestParam UUID guestId,
            @RequestParam UUID userId
    ) {
        int mergedCount = transactionService.mergeGuestToUser(guestId, userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Merged " + mergedCount + " transactions from guest to user");
        response.put("mergedCount", mergedCount);
        response.put("guestId", guestId.toString());
        response.put("userId", userId.toString());

        log.info("[Merge] Merged {} transactions from guest {} to user {}", mergedCount, guestId, userId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // HELPER - Safe UUID parse
    // ============================================================
    private UUID safeUuid(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return UUID.fromString(value);
        } catch (Exception e) {
            return null;
        }
    }

    // ============================================================
    // HELPER - Build response từ TransactionRecord
    // ============================================================
    private Map<String, Object> buildTransactionResponse(TransactionRecord tx) {
        Map<String, Object> result = new HashMap<>();

        result.put("id", tx.getId());
        result.put("date", tx.getOccurredAt().toLocalDate().toString());
        result.put("occurredAt", tx.getOccurredAt().toString());
        result.put("type", tx.getType().name());
        result.put("amountMinor", tx.getAmountMinor());
        result.put("currency", tx.getCurrency());
        result.put("note", tx.getNote());
        result.put("categoryId", tx.getCategoryId());
        result.put("memberId", tx.getMemberId());
        result.put("createdAt", tx.getCreatedAt().toString());
        result.put("updatedAt", tx.getUpdatedAt().toString());
        
        // Thêm ownerGuestId để FE biết transaction này từ guest (cần lấy category từ guest)
        result.put("ownerGuestId", tx.getOwnerGuestId());

        // Resolve category name from entity_categories
        if (tx.getCategoryId() != null) {
            entityCategoryRepository.findById(tx.getCategoryId())
                    .ifPresent(cat -> result.put("categoryName", cat.getName()));
        }

        // Resolve member name
        if (tx.getMemberId() != null) {
            memberRepository.findById(tx.getMemberId())
                    .ifPresent(member -> result.put("memberName", member.getDisplayName()));
        }

        return result;
    }
}
