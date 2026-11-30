package com.learn.javacode.service;

import com.learn.javacode.dto.TagDto;
import com.learn.javacode.dto.TagRequest;
import com.learn.javacode.entity.Note;
import com.learn.javacode.entity.Tag;
import com.learn.javacode.repository.NoteRepository;
import com.learn.javacode.repository.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TagService {
    private final TagRepository tagRepository;
    private final NoteRepository noteRepository;
    private final IdService idService;

    public TagService(TagRepository tagRepository, NoteRepository noteRepository, IdService idService) {
        this.tagRepository = tagRepository;
        this.noteRepository = noteRepository;
        this.idService = idService;
    }

    @Transactional(readOnly = true)
    public List<TagDto> list() {
        return tagRepository.findAll().stream().map(TagDto::from).toList();
    }

    @Transactional
    public TagDto create(TagRequest req) {
        Tag t = new Tag();
        t.setId(req.id() != null && !req.id().isBlank() ? req.id() : idService.newId("tag"));
        t.setName(req.name() != null ? req.name().trim() : "未命名标签");
        t.setColor(req.color() != null ? req.color() : "blue");
        return TagDto.from(tagRepository.save(t));
    }

    @Transactional
    public TagDto update(String id, TagRequest req) {
        Tag t = tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "标签不存在"));
        if (req.name() != null) t.setName(req.name().trim());
        if (req.color() != null) t.setColor(req.color());
        return TagDto.from(tagRepository.save(t));
    }

    @Transactional
    public void delete(String id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "标签不存在"));
        List<Note> notes = noteRepository.findAll();
        for (Note n : notes) {
            n.getTags().removeIf(t -> t.getId().equals(id));
        }
        tagRepository.delete(tag);
    }
}
