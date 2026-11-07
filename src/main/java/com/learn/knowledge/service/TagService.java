package com.learn.knowledge.service;

import com.learn.knowledge.dto.TagDto;
import com.learn.knowledge.entity.Note;
import com.learn.knowledge.entity.Tag;
import com.learn.knowledge.exception.NotFoundException;
import com.learn.knowledge.repository.NoteRepository;
import com.learn.knowledge.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final NoteRepository noteRepository;

    public TagService(TagRepository tagRepository, NoteRepository noteRepository) {
        this.tagRepository = tagRepository;
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<TagDto> list() {
        return tagRepository.findAll().stream()
                .map(tag -> new TagDto(tag.getId(), tag.getName(), tag.getColor()))
                .toList();
    }

    @Transactional
    public TagDto create(TagDto request) {
        String id = request.id() == null || request.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : request.id();
        Tag tag = new Tag(id, normalizeName(request.name()), defaultColor(request.color()));
        tagRepository.save(tag);
        return toDto(tag);
    }

    @Transactional
    public TagDto update(String id, TagDto request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("标签不存在: " + id));
        if (request.name() != null && !request.name().isBlank()) {
            tag.setName(request.name().trim());
        }
        if (request.color() != null && !request.color().isBlank()) {
            tag.setColor(request.color());
        }
        tagRepository.save(tag);
        return toDto(tag);
    }

    @Transactional
    public void delete(String id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("标签不存在: " + id));
        List<Note> notes = noteRepository.findByTagsId(id);
        notes.forEach(note -> note.getTags().removeIf(item -> item.getId().equals(id)));
        noteRepository.saveAll(notes);
        tagRepository.delete(tag);
    }

    private TagDto toDto(Tag tag) {
        return new TagDto(tag.getId(), tag.getName(), tag.getColor());
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("标签名称不能为空");
        }
        return name.trim();
    }

    private String defaultColor(String color) {
        return color == null || color.isBlank() ? "blue" : color;
    }
}
