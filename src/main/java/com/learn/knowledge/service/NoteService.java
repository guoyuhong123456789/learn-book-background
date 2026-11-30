package com.learn.knowledge.service;

import com.learn.knowledge.dto.NoteRequest;
import com.learn.knowledge.dto.NoteResponse;
import com.learn.knowledge.entity.Note;
import com.learn.knowledge.entity.Tag;
import com.learn.knowledge.exception.NotFoundException;
import com.learn.knowledge.repository.NoteRepository;
import com.learn.knowledge.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;
    private final CategoryService categoryService;

    public NoteService(NoteRepository noteRepository,
                       TagRepository tagRepository,
                       CategoryService categoryService) {
        this.noteRepository = noteRepository;
        this.tagRepository = tagRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> list() {
        return noteRepository.findAllByOrderByUpdatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NoteResponse get(String id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public NoteResponse create(NoteRequest request) {
        Note note = new Note();
        note.setId(request.id() == null || request.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : request.id());
        String content = request.content() == null ? "" : request.content();
        note.setContent(content);
        note.setTitle(fallbackTitle(request.title(), content));
        note.setCategory(categoryService.resolve(request.categoryId()));
        note.setStarred(Boolean.TRUE.equals(request.starred()));
        applyTags(note, request.tagIds());
        Instant now = Instant.now();
        note.setCreatedAt(request.createdAt() != null ? request.createdAt() : now);
        note.setUpdatedAt(request.updatedAt() != null ? request.updatedAt() : now);
        noteRepository.save(note);
        return toResponse(note);
    }

    @Transactional
    public NoteResponse update(String id, NoteRequest request) {
        Note note = getEntity(id);
        if (request.content() != null) {
            note.setContent(request.content());
        }
        String content = note.getContent();
        note.setTitle(fallbackTitle(request.title(), content));
        note.setCategory(categoryService.resolve(request.categoryId()));
        if (request.tagIds() != null) {
            applyTags(note, request.tagIds());
        }
        if (request.starred() != null) {
            note.setStarred(request.starred());
        }
        note.setUpdatedAt(Instant.now());
        noteRepository.save(note);
        return toResponse(note);
    }

    @Transactional
    public NoteResponse toggleStar(String id) {
        Note note = getEntity(id);
        note.setStarred(!note.isStarred());
        note.setUpdatedAt(Instant.now());
        noteRepository.save(note);
        return toResponse(note);
    }

    @Transactional
    public void delete(String id) {
        Note note = getEntity(id);
        noteRepository.delete(note);
    }

    @Transactional
    public void clearAll() {
        noteRepository.deleteAll();
    }

    @Transactional(readOnly = true)
    public Note getEntity(String id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("笔记不存在: " + id));
    }

    public NoteResponse toResponse(Note note) {
        List<String> tagIds = note.getTags().stream().map(Tag::getId).toList();
        String categoryId = note.getCategory() != null ? note.getCategory().getId() : null;
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                categoryId,
                tagIds,
                note.isStarred(),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }

    private void applyTags(Note note, List<String> tagIds) {
        if (tagIds == null) {
            note.setTags(new LinkedHashSet<>());
            return;
        }
        note.setTags(new LinkedHashSet<>(tagRepository.findAllById(tagIds)));
    }

    public static String fallbackTitle(String title, String content) {
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        if (content != null) {
            for (String rawLine : content.split("\n", 40)) {
                String line = rawLine.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.startsWith("#")) {
                    return line.replaceFirst("^#+\\s*", "").trim();
                }
                return line.length() > 60 ? line.substring(0, 60) : line;
            }
        }
        return "未命名笔记";
    }
}
