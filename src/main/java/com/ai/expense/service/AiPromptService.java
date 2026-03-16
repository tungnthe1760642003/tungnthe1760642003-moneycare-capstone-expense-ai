package com.ai.expense.service;

import com.ai.expense.model.AiPrompt;
import com.ai.expense.repository.AiPromptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiPromptService {

    private final AiPromptRepository aiPromptRepository;

    /**
     * Lấy prompt đang active theo code
     * Ví dụ code = "transaction_extract"
     */
    public Optional<AiPrompt> getActiveAiPromptByCode(String code) {
        return aiPromptRepository.findByCodeAndIsActive(code, true);
    }

    /**
     * Tạo hoặc update prompt (nếu mày muốn quản trị)
     */
    public AiPrompt save(AiPrompt p) {
        if (p.getCode() == null || p.getCode().isBlank()) {
            throw new IllegalArgumentException("Prompt code is required");
        }
        return aiPromptRepository.save(p);
    }

    /**
     * Toggle trạng thái (active <-> inactive)
     */
    public AiPrompt toggle(UUID id) {
        AiPrompt p = aiPromptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prompt not found"));

        p.setIsActive(!p.getIsActive());
        return aiPromptRepository.save(p);
    }
}
