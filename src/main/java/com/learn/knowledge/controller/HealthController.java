package com.learn.knowledge.controller;

import com.learn.knowledge.dto.HealthResponse;
import com.learn.knowledge.repository.CategoryRepository;
import com.learn.knowledge.repository.NoteRepository;
import com.learn.knowledge.repository.TagRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final DataSource dataSource;
    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    public HealthController(DataSource dataSource,
                            NoteRepository noteRepository,
                            CategoryRepository categoryRepository,
                            TagRepository tagRepository) {
        this.dataSource = dataSource;
        this.noteRepository = noteRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
    }

    @GetMapping
    public HealthResponse health() {
        String database = "unknown";
        String status = "ok";
        try (Connection connection = dataSource.getConnection()) {
            database = connection.getMetaData().getDatabaseProductName()
                    + " " + connection.getMetaData().getDatabaseProductVersion();
        } catch (Exception ex) {
            status = "degraded";
            database = "unavailable: " + ex.getMessage();
        }
        return new HealthResponse(
                status,
                database,
                noteRepository.count(),
                categoryRepository.count(),
                tagRepository.count());
    }
}
