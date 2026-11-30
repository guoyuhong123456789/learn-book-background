package com.learn.javacode.controller;

import com.learn.javacode.dto.TagDto;
import com.learn.javacode.dto.TagRequest;
import com.learn.javacode.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public List<TagDto> list() {
        return tagService.list();
    }

    @PostMapping
    public TagDto create(@RequestBody(required = false) TagRequest req) {
        return tagService.create(req == null ? new TagRequest(null, null, null) : req);
    }

    @PutMapping("/{id}")
    public TagDto update(@PathVariable String id, @RequestBody(required = false) TagRequest req) {
        return tagService.update(id, req == null ? new TagRequest(null, null, null) : req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        tagService.delete(id);
    }
}
