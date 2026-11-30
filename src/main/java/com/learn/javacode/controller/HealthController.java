package com.learn.javacode.controller;

import com.learn.javacode.repository.CategoryRepository;
import com.learn.javacode.repository.NoteRepository;
import com.learn.javacode.repository.TagRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    public HealthController(NoteRepository noteRepository, CategoryRepository categoryRepository, TagRepository tagRepository) {
        this.noteRepository = noteRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
    }

    @GetMapping
    public Map<String, Object> health() {
        Map<String, Object> res = new LinkedHashMap<>();
        try {
            long notes = noteRepository.count();
            long categories = categoryRepository.count();
            long tags = tagRepository.count();
            res.put("status", "ok");
            res.put("database", "mysql");
            res.put("notes", notes);
            res.put("categories", categories);
            res.put("tags", tags);
        } catch (Exception e) {
            res.put("status", "error");
            res.put("database", "unavailable");
            res.put("notes", 0);
            res.put("categories", 0);
            res.put("tags", 0);
        }
        return res;
    }
}
