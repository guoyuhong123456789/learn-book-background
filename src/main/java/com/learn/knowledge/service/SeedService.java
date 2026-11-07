package com.learn.knowledge.service;

import com.learn.knowledge.dto.NoteRequest;
import com.learn.knowledge.entity.Category;
import com.learn.knowledge.entity.Tag;
import com.learn.knowledge.repository.CategoryRepository;
import com.learn.knowledge.repository.NoteRepository;
import com.learn.knowledge.repository.TagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class SeedService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedService.class);

    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final NoteService noteService;

    public SeedService(NoteRepository noteRepository,
                       CategoryRepository categoryRepository,
                       TagRepository tagRepository,
                       NoteService noteService) {
        this.noteRepository = noteRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.noteService = noteService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureCategory("cat_project", "项目复盘", "#1677ff");
        ensureCategory("cat_interview", "面试准备", "#722ed1");
        ensureCategory("cat_ai", "AI 工程", "#13c2c2");

        ensureTag("tag_rag", "RAG", "blue");
        ensureTag("tag_eval", "评测", "green");
        ensureTag("tag_interview", "面试", "purple");
        ensureTag("tag_qa", "问答", "orange");
        ensureTag("tag_langgraph", "LangGraph", "cyan");
        ensureTag("tag_backend", "后端", "geekblue");

        if (noteRepository.count() > 0) {
            return;
        }

        seedNote("note_eval", "seeds/eval.md", "cat_project",
                List.of("tag_rag", "tag_eval"), 2);
        seedNote("note_interview", "seeds/interview-qa.md", "cat_interview",
                List.of("tag_interview", "tag_qa"), 1);
        seedNote("note_rag", "seeds/rag-service.md", "cat_project",
                List.of("tag_rag", "tag_backend", "tag_langgraph"), 5);

        log.info("Seeded {} starter notes", noteRepository.count());
    }

    private void seedNote(String id, String resourcePath, String categoryId,
                          List<String> tagIds, int daysAgo) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            String content = resource.getContentAsString(StandardCharsets.UTF_8);
            Instant updatedAt = Instant.now().minus(daysAgo, ChronoUnit.DAYS);
            Instant createdAt = updatedAt.minus(3, ChronoUnit.DAYS);
            noteService.create(new NoteRequest(
                    id,
                    null,
                    content,
                    categoryId,
                    tagIds,
                    false,
                    createdAt,
                    updatedAt));
        } catch (IOException ex) {
            log.warn("Failed to seed note from {}: {}", resourcePath, ex.getMessage());
        }
    }

    private void ensureCategory(String id, String name, String color) {
        if (categoryRepository.existsById(id)) {
            return;
        }
        categoryRepository.save(new Category(id, name, color));
    }

    private void ensureTag(String id, String name, String color) {
        if (tagRepository.existsById(id)) {
            return;
        }
        tagRepository.save(new Tag(id, name, color));
    }
}
