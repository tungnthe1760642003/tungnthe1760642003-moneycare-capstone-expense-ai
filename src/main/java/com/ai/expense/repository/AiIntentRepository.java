package com.ai.expense.repository;

import com.ai.expense.model.AiIntent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiIntentRepository extends JpaRepository<AiIntent, UUID> {

    /**
     * Tìm intent theo code
     */
    Optional<AiIntent> findByCode(String code);

    /**
     * Tìm intent theo code và trạng thái active
     */
    Optional<AiIntent> findByCodeAndIsActive(String code, Boolean isActive);

    /**
     * Tìm intent theo intent group
     */
    List<AiIntent> findByIntentGroup(String intentGroup);

    /**
     * Tìm intent theo intent group và trạng thái active
     */
    List<AiIntent> findByIntentGroupAndIsActive(String intentGroup, Boolean isActive);

    /**
     * Tìm tất cả intent active
     */
    @Query("SELECT ai FROM AiIntent ai WHERE ai.isActive = true ORDER BY ai.name")
    List<AiIntent> findAllActive();

    /**
     * Tìm intent theo name (tìm kiếm gần đúng)
     */
    List<AiIntent> findByNameContainingIgnoreCase(String name);

    /**
     * Tìm intent theo name và trạng thái active
     */
    List<AiIntent> findByNameContainingIgnoreCaseAndIsActive(String name, Boolean isActive);

    /**
     * Kiểm tra xem code đã tồn tại chưa (trừ trường hợp update cùng một record)
     */
    @Query("SELECT COUNT(ai) > 0 FROM AiIntent ai WHERE ai.code = :code AND ai.id != :id")
    boolean existsByCodeAndIdNot(@Param("code") String code, @Param("id") UUID id);

    /**
     * Kiểm tra xem code đã tồn tại chưa
     */
    boolean existsByCode(String code);

    /**
     * Tìm intent theo description (tìm kiếm gần đúng)
     */
    List<AiIntent> findByDescriptionContainingIgnoreCase(String description);

    /**
     * Tìm intent theo description và trạng thái active
     */
    List<AiIntent> findByDescriptionContainingIgnoreCaseAndIsActive(String description, Boolean isActive);
}
