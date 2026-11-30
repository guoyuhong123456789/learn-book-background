package com.learn.javacode.service;

import com.learn.javacode.dto.CategoryRequest;
import com.learn.javacode.dto.ImportRequest;
import com.learn.javacode.dto.NoteRequest;
import com.learn.javacode.dto.TagRequest;
import com.learn.javacode.entity.Category;
import com.learn.javacode.entity.Note;
import com.learn.javacode.entity.Tag;
import com.learn.javacode.repository.CategoryRepository;
import com.learn.javacode.repository.NoteRepository;
import com.learn.javacode.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class ImportService {
    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final IdService idService;

    public ImportService(NoteRepository noteRepository, CategoryRepository categoryRepository, TagRepository tagRepository, IdService idService) {
        this.noteRepository = noteRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.idService = idService;
    }

    @Transactional
    public Map<String, Object> importData(ImportRequest req) {
        String mode = req.mode() == null ? "replace" : req.mode();
        List<CategoryRequest> cats = req.categories() == null ? List.of() : req.categories();
        List<TagRequest> tags = req.tags() == null ? List.of() : req.tags();
        List<NoteRequest> notes = req.notes() == null ? List.of() : req.notes();

        if ("replace".equalsIgnoreCase(mode)) {
            noteRepository.deleteAll();
            // clear join table via deleteAll on notes done; tags/categories can be replaced
            tagRepository.deleteAll();
            categoryRepository.deleteAll();
        }

        int imported = 0;

        Map<String, Category> catMap = new HashMap<>();
        for (CategoryRequest c : cats) {
            Category entity = categoryRepository.findById(nullToEmpty(c.id())).orElse(new Category());
            if (entity.getId() == null) {
                entity.setId(c.id() != null && !c.id().isBlank() ? c.id() : idService.newId("cat"));
            } else {
                entity.setId(c.id());
            }
            // ensure id
            if (c.id() != null && !c.id().isBlank()) entity.setId(c.id());
            entity.setName(c.name() != null ? c.name() : "未命名分类");
            entity.setColor(c.color() != null ? c.color() : "#1677ff");
            categoryRepository.save(entity);
            catMap.put(entity.getId(), entity);
            imported++;
        }

        Map<String, Tag> tagMap = new HashMap<>();
        // include existing tags for merge resolution
        tagRepository.findAll().forEach(t -> tagMap.put(t.getId(), t));
        for (TagRequest t : tags) {
            Tag entity = (t.id() != null) ? tagRepository.findById(t.id()).orElse(new Tag()) : new Tag();
            if (t.id() != null && !t.id().isBlank()) entity.setId(t.id());
            if (entity.getId() == null) entity.setId(idService.newId("tag"));
            entity.setName(t.name() != null ? t.name() : "未命名标签");
            entity.setColor(t.color() != null ? t.color() : "blue");
            tagRepository.save(entity);
            tagMap.put(entity.getId(), entity);
            imported++;
        }

        Instant now = Instant.now();
        for (NoteRequest n : notes) {
            Note entity = (n.id() != null) ? noteRepository.findById(n.id()).orElse(new Note()) : new Note();
            if (n.id() != null && !n.id().isBlank()) entity.setId(n.id());
            if (entity.getId() == null) entity.setId(idService.newId("note"));
            entity.setTitle(n.title() != null && !n.title().trim().isEmpty() ? n.title().trim() : "未命名笔记");
            entity.setContent(n.content() != null ? n.content() : "");
            entity.setCategoryId(n.categoryId());
            entity.setStarred(n.starred() != null && n.starred());
            entity.setCreatedAt(n.createdAt() != null ? n.createdAt() : now);
            entity.setUpdatedAt(n.updatedAt() != null ? n.updatedAt() : now);
            if (n.tagIds() != null) {
                java.util.Set<Tag> resolved = new HashSet<>();
                for (String tid : n.tagIds()) {
                    Tag tg = tagMap.get(tid);
                    if (tg == null) tg = tagRepository.findById(tid).orElse(null);
                    if (tg != null) resolved.add(tg);
                }
                entity.setTags(resolved);
            } else {
                entity.setTags(new HashSet<>());
            }
            noteRepository.save(entity);
            imported++;
        }

        Map<String, Object> res = new HashMap<>();
        res.put("imported", imported);
        res.put("mode", mode.toLowerCase());
        return res;
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
