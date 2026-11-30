package com.learn.javacode.service;

import com.learn.javacode.dto.NoteDto;
import com.learn.javacode.dto.NoteRequest;
import com.learn.javacode.entity.Note;
import com.learn.javacode.entity.Tag;
import com.learn.javacode.repository.NoteRepository;
import com.learn.javacode.repository.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NoteService {
    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;
    private final IdService idService;

    public NoteService(NoteRepository noteRepository, TagRepository tagRepository, IdService idService) {
        this.noteRepository = noteRepository;
        this.tagRepository = tagRepository;
        this.idService = idService;
    }

    @Transactional(readOnly = true)
    public List<NoteDto> list() {
        return noteRepository.findAll().stream().map(NoteDto::from).toList();
    }

    @Transactional(readOnly = true)
    public NoteDto get(String id) {
        return NoteDto.from(find(id));
    }

    @Transactional
    public NoteDto create(NoteRequest req) {
        Instant now = Instant.now();
        Note n = new Note();
        n.setId(req.id() != null && !req.id().isBlank() ? req.id() : idService.newId("note"));
        n.setTitle(normalizeTitle(req.title()));
        n.setContent(req.content() != null ? req.content() : "");
        n.setCategoryId(req.categoryId());
        n.setStarred(req.starred() != null && req.starred());
        n.setCreatedAt(req.createdAt() != null ? req.createdAt() : now);
        n.setUpdatedAt(req.updatedAt() != null ? req.updatedAt() : now);
        n.setTags(resolveTags(req.tagIds()));
        return NoteDto.from(noteRepository.save(n));
    }

    @Transactional
    public NoteDto update(String id, NoteRequest req) {
        Note n = find(id);
        if (req.title() != null) n.setTitle(normalizeTitle(req.title()));
        if (req.content() != null) n.setContent(req.content());
        // frontend PUT sends full editable payload; allow clearing category
        if (req.title() != null || req.content() != null || req.tagIds() != null || req.starred() != null || req.categoryId() != null) {
            n.setCategoryId(req.categoryId());
        } else {
            n.setCategoryId(req.categoryId());
        }
        if (req.tagIds() != null) n.setTags(resolveTags(req.tagIds()));
        if (req.starred() != null) n.setStarred(req.starred());
        n.setUpdatedAt(Instant.now());
        return NoteDto.from(noteRepository.save(n));
    }

    @Transactional
    public NoteDto toggleStar(String id) {
        Note n = find(id);
        n.setStarred(!n.isStarred());
        n.setUpdatedAt(Instant.now());
        return NoteDto.from(noteRepository.save(n));
    }

    @Transactional
    public void delete(String id) {
        if (!noteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "笔记不存在");
        }
        noteRepository.deleteById(id);
    }

    @Transactional
    public void clearAll() {
        noteRepository.deleteAll();
    }

    private Note find(String id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "笔记不存在"));
    }

    private Set<Tag> resolveTags(List<String> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) return new HashSet<>();
        List<Tag> tags = tagRepository.findAllById(tagIds);
        return new HashSet<>(tags);
    }

    private String normalizeTitle(String title) {
        if (title == null || title.trim().isEmpty()) return "未命名笔记";
        return title.trim();
    }


}
