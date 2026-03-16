package com.ai.expense.migration;
import org.springframework.stereotype.Service;
import com.ai.expense.util.TimeZoneUtil;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.*;
@Service
public class MigrationService {

    private final JdbcTemplate jdbcTemplate;
    private final MigrationHistoryRepo historyRepo;

    public MigrationService(JdbcTemplate jdbcTemplate, MigrationHistoryRepo historyRepo) {
        this.jdbcTemplate = jdbcTemplate;
        this.historyRepo = historyRepo;
    }

    public void runMigrations() throws IOException {
        Path migrationDir = Paths.get("src/main/resources/db/migration");

        List<MigrationScript> scripts = Files.list(migrationDir)
                .filter(p -> p.toString().endsWith(".sql"))
                .map(this::parseScript)
                .sorted(Comparator.comparing(MigrationScript::getVersion))
                .collect(Collectors.toList());

        Set<String> applied = new HashSet<>(historyRepo.findAppliedVersions());

        for (MigrationScript script : scripts) {
            if (applied.contains(script.getVersion())) {
                System.out.println("Skipping already applied: " + script.getFilename());
                continue;
            }
            applyScript(script);
        }
    }

    private MigrationScript parseScript(Path path) {
        try {
            String filename = path.getFileName().toString();
            String[] parts = filename.split("__", 2);
            String version = parts[0].substring(1); // remove "V"
            String description = parts.length > 1 ? parts[1].replace(".sql", "") : "";

            String content = SqlScriptReader.readContent(path);
            String checksum = SqlScriptReader.calculateChecksum(content);

            MigrationScript script = new MigrationScript();
            script.setVersion(version);
            script.setDescription(description);
            script.setFilename(filename);
            script.setContent(content);
            script.setChecksum(checksum);
            return script;
        } catch (IOException e) {
            throw new RuntimeException("Error reading migration script: " + path, e);
        }
    }

    @Transactional
    public void applyScript(MigrationScript script) {
        MigrationHistory history = new MigrationHistory();
        history.setVersion(script.getVersion());
        history.setDescription(script.getDescription());
        history.setChecksum(script.getChecksum());
        history.setExecutedAt(TimeZoneUtil.nowOffsetDateTime());

        try {
            Arrays.stream(script.getContent().split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(jdbcTemplate::execute);

            history.setStatus("SUCCESS");
            historyRepo.save(history);
            System.out.println("Applied migration: " + script.getFilename());
        } catch (Exception e) {
            history.setStatus("FAILED");
            history.setErrorMessage(e.getMessage());
            historyRepo.save(history);
            throw new RuntimeException("Migration failed: " + script.getFilename(), e);
        }
    }
}
