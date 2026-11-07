package com.learn.knowledge.service;

import com.learn.knowledge.dto.CategoryDto;
import com.learn.knowledge.entity.Category;
import com.learn.knowledge.entity.Note;
import com.learn.knowledge.exception.NotFoundException;
import com.learn.knowledge.repository.CategoryRepository;
import com.learn.knowledge.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;

    public CategoryService(CategoryRepository categoryRepository, NoteRepository noteRepository) {
        this.categoryRepository = categoryRepository;
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> list() {
        return categoryRepository.findAll().stream()
                .map(category -> new CategoryDto(category.getId(), category.getName(), category.getColor()))
                .toList();
    }

    @Transactional
    public CategoryDto create(CategoryDto request) {
        String id = request.id() == null || request.id().isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : request.id();
        Category category = new Category(id, normalizeName(request.name()), defaultColor(request.color()));
        categoryRepository.save(category);
        return toDto(category);
    }

    @Transactional
    public CategoryDto update(String id, CategoryDto request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在: " + id));
        if (request.name() != null && !request.name().isBlank()) {
            category.setName(request.name().trim());
        }
        if (request.color() != null && !request.color().isBlank()) {
            category.setColor(request.color());
        }
        categoryRepository.save(category);
        return toDto(category);
    }

    @Transactional
    public void delete(String id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在: " + id));
        List<Note> notes = noteRepository.findByCategoryId(id);
        notes.forEach(note -> note.setCategory(null));
        noteRepository.saveAll(notes);
        categoryRepository.delete(category);
    }

    public Category resolve(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            return null;
        }
        return categoryRepository.findById(categoryId).orElse(null);
    }

    private CategoryDto toDto(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getColor());
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("分类名称不能为空");
        }
        return name.trim();
    }

    private String defaultColor(String color) {
        return color == null || color.isBlank() ? "#1677ff" : color;
    }
}
