package com.ai.expense.service;

import com.ai.expense.model.EntityCategory;
import com.ai.expense.repository.EntityCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final EntityCategoryRepository entityCategoryRepository;

    /**
     * Tìm category_id từ entity_categories (public schema)
     * Không tạo mới, chỉ trả về categoryId nếu tìm thấy
     */
    public UUID resolveCategoryId(
            String categoryName,
            UUID ownerUserId,
            UUID ownerGuestId,
            UUID ownerHouseholdId
    ) {
        if (categoryName == null || categoryName.isBlank()) {
            return null;
        }

        // Tìm trong public.entity_categories
        List<EntityCategory> entities = entityCategoryRepository.searchEntityCategory(
                categoryName,
                ownerUserId,
                ownerGuestId,
                ownerHouseholdId
        );

        if (entities.isEmpty()) {
            log.warn("⚠ Category '{}' not found in entity_categories", categoryName);
            return null;
        }

        // Ưu tiên exact match
        for (EntityCategory ec : entities) {
            if (ec.getName().equalsIgnoreCase(categoryName)) {
                log.info("✅ Category matched: {} -> {}", categoryName, ec.getCategoryId());
                return ec.getCategoryId();
            }
        }

        // Fallback: lấy thằng đầu tiên
        EntityCategory chosen = entities.get(0);
        log.info("✅ Category fuzzy matched: {} -> {} ({})", categoryName, chosen.getName(), chosen.getCategoryId());
        return chosen.getCategoryId();
    }
}
