package com.learn.knowledge.controller;

import com.learn.knowledge.dto.NoteRequest;
import com.learn.knowledge.dto.NoteResponse;
import com.learn.knowledge.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteResponse> list() {
        return noteService.list();
    }

    @GetMapping("/{id}")
    public NoteResponse get(@PathVariable String id) {
        return noteService.get(id);
    }

    @PostMapping
    public ResponseEntity<NoteResponse> create(@RequestBody NoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(request));
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable String id, @RequestBody NoteRequest request) {
        return noteService.update(id, request);
    }

    @PatchMapping("/{id}/star")
    public NoteResponse toggleStar(@PathVariable String id) {
        return noteService.toggleStar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        noteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearAll() {
        noteService.clearAll();
        return ResponseEntity.noContent().build();
    }
}
