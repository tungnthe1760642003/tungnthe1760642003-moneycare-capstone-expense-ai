package com.ai.expense.migration;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MigrationHistoryRepo {

    private final JdbcTemplate jdbcTemplate;

    public MigrationHistoryRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        createHistoryTableIfNotExists();
    }

    private void createHistoryTableIfNotExists() {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS migration_history (
                        id BIGSERIAL PRIMARY KEY,                -- tự tăng, không cần insert thủ công
                        version VARCHAR(50) NOT NULL UNIQUE,     -- số version (V1, V2, V3...)
                        description TEXT,                        -- mô tả migration
                        checksum VARCHAR(100),                   -- hash file để detect thay đổi
                        status VARCHAR(20) NOT NULL,             -- trạng thái: SUCCESS / FAILED
                        error_message TEXT,                      -- lưu lỗi nếu có
                        executed_at TIMESTAMP NOT NULL DEFAULT now()  -- thời điểm chạy
                    );
                
                    -- Index để tra cứu nhanh theo version
                    CREATE UNIQUE INDEX IF NOT EXISTS idx_migration_history_version
                        ON migration_history(version);
        """);
    }

    public void save(MigrationHistory history) {
        jdbcTemplate.update("""
            INSERT INTO migration_history (version, description, checksum, status, error_message, executed_at)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (version) DO UPDATE
            SET status = EXCLUDED.status,
                error_message = EXCLUDED.error_message,
                executed_at = EXCLUDED.executed_at
        """, history.getVersion(), history.getDescription(), history.getChecksum(),
                history.getStatus(), history.getErrorMessage(), history.getExecutedAt());
    }

    public List<String> findAppliedVersions() {
        return jdbcTemplate.queryForList("SELECT version FROM migration_history WHERE status='SUCCESS'", String.class);
    }
}
