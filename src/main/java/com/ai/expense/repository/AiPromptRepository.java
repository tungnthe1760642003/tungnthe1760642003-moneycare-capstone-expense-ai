package com.ai.expense.repository;

import com.ai.expense.model.AiPrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiPromptRepository extends JpaRepository<AiPrompt, UUID> {

    /**
     * Tìm prompt theo code
     */
    Optional<AiPrompt> findByCode(String code);

    /**
     * Tìm prompt theo intent code
     */
    List<AiPrompt> findByIntentCode(String intentCode);

    /**
     * Tìm prompt theo kind
     */
    List<AiPrompt> findByKind(String kind);

    /**
     * Tìm prompt theo trạng thái active
     */
    List<AiPrompt> findByIsActive(Boolean isActive);

    /**
     * Tìm prompt theo code và trạng thái active
     */
    Optional<AiPrompt> findByCodeAndIsActive(String code, Boolean isActive);

    /**
     * Tìm prompt theo intent code và trạng thái active
     */
    List<AiPrompt> findByIntentCodeAndIsActive(String intentCode, Boolean isActive);

    /**
     * Tìm prompt theo kind và trạng thái active
     */
    List<AiPrompt> findByKindAndIsActive(String kind, Boolean isActive);

    /**
     * Tìm tất cả prompt active
     */
    @Query("SELECT ap FROM AiPrompt ap WHERE ap.isActive = true")
    List<AiPrompt> findAllActive();

    /**
     * Tìm prompt theo model
     */
    List<AiPrompt> findByModel(String model);

    /**
     * Tìm prompt theo model và trạng thái active
     */
    List<AiPrompt> findByModelAndIsActive(String model, Boolean isActive);

    /**
     * Kiểm tra xem code đã tồn tại chưa (trừ trường hợp update cùng một record)
     */
    @Query("SELECT COUNT(ap) > 0 FROM AiPrompt ap WHERE ap.code = :code AND ap.id != :id")
    boolean existsByCodeAndIdNot(@Param("code") String code, @Param("id") UUID id);

    /**
     * Kiểm tra xem code đã tồn tại chưa
     */
    boolean existsByCode(String code);
}
