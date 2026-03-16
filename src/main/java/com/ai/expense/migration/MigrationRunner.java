package com.ai.expense.migration;

import org.springframework.boot.CommandLineRunner;

import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//@SpringBootApplication
public class MigrationRunner implements CommandLineRunner {

    private final MigrationService migrationService;

    public MigrationRunner(MigrationService migrationService) {
        this.migrationService = migrationService;
    }

    public static void main(String[] args) {
        SpringApplication.run(MigrationRunner.class, args);
    }

    @Override
    public void run(String... args) throws IOException {
        migrationService.runMigrations();
    }
}
