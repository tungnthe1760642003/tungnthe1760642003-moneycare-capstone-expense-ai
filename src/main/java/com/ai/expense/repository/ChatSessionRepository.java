package com.ai.expense.repository;

import com.ai.expense.model.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
    Optional<ChatSession> findBySessionIdAndIsCompleted(String sessionId, boolean isCompleted);
}