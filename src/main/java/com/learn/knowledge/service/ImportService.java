package com.learn.knowledge.service;

import com.learn.knowledge.dto.CategoryDto;
import com.learn.knowledge.dto.ImportRequest;
import com.learn.knowledge.dto.NoteRequest;
import com.learn.knowledge.dto.TagDto;
import com.learn.knowledge.entity.Category;
import com.learn.knowledge.entity.Note;
import com.learn.knowledge.entity.Tag;
import com.learn.knowledge.repository.CategoryRepository;
import com.learn.knowledge.repository.NoteRepository;
import com.learn.knowledge.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class ImportService {

    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    public ImportService(NoteRepository noteRepository,
                         CategoryRepository categoryRepository,
                         TagRepository tagRepository) {
        this.noteRepository = noteRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional
    public int importAll(ImportRequest request) {
        boolean replace = "replace".equalsIgnoreCase(request.modeOrDefault());
        if (replace) {
            List<Note> existing = noteRepository.findAll();
            existing.forEach(note -> note.getTags().clear());
            noteRepository.saveAll(existing);
            noteRepository.deleteAll(existing);
            noteRepository.flush();
            categoryRepository.deleteAll();
            tagRepository.deleteAll();
        }

        if (request.categories() != null) {
            request.categories().forEach(this::upsertCategory);
        }
        if (request.tags() != null) {
            request.tags().forEach(this::upsertTag);
        }

        int imported = 0;
        if (request.notes() != null) {
            for (NoteRequest noteRequest : request.notes()) {
                upsertNote(noteRequest);
                imported++;
            }
        }
        return imported;
    }

    private void upsertCategory(CategoryDto dto) {
        String id = dto.id() == null || dto.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : dto.id();
        Category category = categoryRepository.findById(id).orElseGet(() -> new Category(id, dto.name(), dto.color()));
        if (dto.name() != null && !dto.name().isBlank()) {
            category.setName(dto.name().trim());
        }
        if (dto.color() != null && !dto.color().isBlank()) {
            category.setColor(dto.color());
        }
        categoryRepository.save(category);
    }

    private void upsertTag(TagDto dto) {
        String id = dto.id() == null || dto.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : dto.id();
        Tag tag = tagRepository.findById(id).orElseGet(() -> new Tag(id, dto.name(), dto.color()));
        if (dto.name() != null && !dto.name().isBlank()) {
            tag.setName(dto.name().trim());
        }
        if (dto.color() != null && !dto.color().isBlank()) {
            tag.setColor(dto.color());
        }
        tagRepository.save(tag);
    }

    private void upsertNote(NoteRequest request) {
        String id = request.id() == null || request.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : request.id();
        Note note = noteRepository.findById(id).orElseGet(() -> {
            Note created = new Note();
            created.setId(id);
            created.setCreatedAt(request.createdAt() != null ? request.createdAt() : Instant.now());
            return created;
        });

        String content = request.content() == null ? "" : request.content();
        note.setContent(content);
        note.setTitle(NoteService.fallbackTitle(request.title(), content));

        note.setCategory(request.categoryId() == null || request.categoryId().isBlank()
                ? null
                : categoryRepository.findById(request.categoryId()).orElse(null));

        if (request.tagIds() == null) {
            note.setTags(new LinkedHashSet<>());
        } else {
            note.setTags(new LinkedHashSet<>(tagRepository.findAllById(request.tagIds())));
        }

        note.setStarred(Boolean.TRUE.equals(request.starred()));
        note.setUpdatedAt(request.updatedAt() != null ? request.updatedAt() : Instant.now());
        noteRepository.save(note);
    }
}
