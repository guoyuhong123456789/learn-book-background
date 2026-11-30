package com.learn.javacode.controller;

import com.learn.javacode.dto.NoteDto;
import com.learn.javacode.dto.NoteRequest;
import com.learn.javacode.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteDto> list() {
        return noteService.list();
    }

    @GetMapping("/{id}")
    public NoteDto get(@PathVariable String id) {
        return noteService.get(id);
    }

    @PostMapping
    public NoteDto create(@RequestBody(required = false) NoteRequest req) {
        return noteService.create(req == null ? new NoteRequest(null, null, null, null, null, null, null, null) : req);
    }

    @PutMapping("/{id}")
    public NoteDto update(@PathVariable String id, @RequestBody(required = false) NoteRequest req) {
        return noteService.update(id, req == null ? new NoteRequest(null, null, null, null, null, null, null, null) : req);
    }

    @PatchMapping("/{id}/star")
    public NoteDto toggleStar(@PathVariable String id) {
        return noteService.toggleStar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        noteService.delete(id);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAll() {
        noteService.clearAll();
    }
}
