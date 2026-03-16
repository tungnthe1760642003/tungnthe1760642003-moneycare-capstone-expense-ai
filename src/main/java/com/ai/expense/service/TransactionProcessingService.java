package com.ai.expense.service;

import com.ai.expense.dto.TransactionData;
import com.ai.expense.model.TransactionRecord;
import com.ai.expense.util.TimeZoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TransactionProcessingService {

    private final TransactionService transactionService;
    private final CategoryService categoryService;

    // 🟢 SAVE nhiều giao dịch
    public List<TransactionRecord> saveAll(
            List<TransactionData.Transaction> txns,
            String guestId,
            String userId
    ) {
        List<TransactionRecord> list = new ArrayList<>();
        for (TransactionData.Transaction tx : txns) {
            list.add(saveSingle(tx, guestId, userId));
        }
        return list;
    }

    // 🟣 Save 1 transaction (logic cũ)
    private TransactionRecord saveSingle(
            TransactionData.Transaction txn,
            String guestId,
            String userId
    ) {
        UUID ownerUser = safeUuid(userId);
        UUID ownerGuest = safeUuid(guestId);

        TransactionRecord record = new TransactionRecord();

        // TYPE
        record.setType(parseType(txn.getTransactionType()));

        // AMOUNT
        record.setAmountMinor(BigDecimal.valueOf(
                txn.getAmount() == null ? 0 : txn.getAmount()
        ));

        // CURRENCY
        record.setCurrency(txn.getCurrency() != null ? txn.getCurrency() : "VND");

        // DATE
        LocalDate date = safeParseDate(txn.getTransactionDate());
        record.setOccurredAt(TimeZoneUtil.dateToOffsetDateTime(date));

        // OWNER
        record.setOwnerUserId(ownerUser);
        record.setOwnerGuestId(ownerGuest);

        // MEMBER
        record.setMemberId(safeUuid(txn.getMemberId()));

        // CATEGORY - Ưu tiên dùng category_id từ chatbot-ai nếu có
        UUID categoryId = safeUuid(txn.getCategoryId());
        if (categoryId == null && txn.getCategoryName() != null && !txn.getCategoryName().isBlank()) {
            // Fallback: resolve từ category_name nếu không có category_id
            categoryId = categoryService.resolveCategoryId(
                    txn.getCategoryName(),
                    ownerUser,
                    ownerGuest,
                    null
            );
        }
        record.setCategoryId(categoryId);

        // NOTE
        record.setNote(txn.getDescription());

        // EXTRA
        Map<String, Object> extra = new HashMap<>();
        extra.put("confidence", txn.getConfidence());
        extra.put("raw_category_name", txn.getCategoryName());
        extra.put("raw_category_id", txn.getCategoryId());
        record.setExtra(extra);

        return transactionService.save(record);
    }

    // Helper methods
    private UUID safeUuid(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return UUID.fromString(value);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate safeParseDate(String v) {
        try {
            return LocalDate.parse(v);
        } catch (Exception e) {
            // fallback về hôm nay theo Vietnam timezone
            return LocalDate.now(TimeZoneUtil.getVietnamZoneId());
        }
    }

    private TransactionRecord.TxnType parseType(String type) {
        if (type == null) return TransactionRecord.TxnType.expense;

        switch (type.toLowerCase()) {
            case "income":
                return TransactionRecord.TxnType.income;
            case "transfer":
                return TransactionRecord.TxnType.transfer;
            default:
                return TransactionRecord.TxnType.expense;
        }
    }

}
