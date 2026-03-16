package com.ai.expense.migration;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class MigrationScript {
    @Id
    private Long id;
    private String version;
    private String description;
    private String filename;
    private String content;
    private String checksum;

    // getters & setters
}
