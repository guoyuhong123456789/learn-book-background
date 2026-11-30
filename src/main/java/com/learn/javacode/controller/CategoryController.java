package com.learn.javacode.controller;

import com.learn.javacode.dto.CategoryDto;
import com.learn.javacode.dto.CategoryRequest;
import com.learn.javacode.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryDto> list() {
        return categoryService.list();
    }

    @PostMapping
    public CategoryDto create(@RequestBody(required = false) CategoryRequest req) {
        return categoryService.create(req == null ? new CategoryRequest(null, null, null) : req);
    }

    @PutMapping("/{id}")
    public CategoryDto update(@PathVariable String id, @RequestBody(required = false) CategoryRequest req) {
        return categoryService.update(id, req == null ? new CategoryRequest(null, null, null) : req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        categoryService.delete(id);
    }
}
