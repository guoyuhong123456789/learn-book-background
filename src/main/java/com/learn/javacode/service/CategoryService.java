package com.learn.javacode.service;

import com.learn.javacode.dto.CategoryDto;
import com.learn.javacode.dto.CategoryRequest;
import com.learn.javacode.entity.Category;
import com.learn.javacode.repository.CategoryRepository;
import com.learn.javacode.repository.NoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;
    private final IdService idService;

    public CategoryService(CategoryRepository categoryRepository, NoteRepository noteRepository, IdService idService) {
        this.categoryRepository = categoryRepository;
        this.noteRepository = noteRepository;
        this.idService = idService;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> list() {
        return categoryRepository.findAll().stream().map(CategoryDto::from).toList();
    }

    @Transactional
    public CategoryDto create(CategoryRequest req) {
        Category c = new Category();
        c.setId(req.id() != null && !req.id().isBlank() ? req.id() : idService.newId("cat"));
        c.setName(req.name() != null ? req.name().trim() : "未命名分类");
        c.setColor(req.color() != null ? req.color() : "#1677ff");
        return CategoryDto.from(categoryRepository.save(c));
    }

    @Transactional
    public CategoryDto update(String id, CategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));
        if (req.name() != null) c.setName(req.name().trim());
        if (req.color() != null) c.setColor(req.color());
        return CategoryDto.from(categoryRepository.save(c));
    }

    @Transactional
    public void delete(String id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在");
        }
        noteRepository.findByCategoryId(id).forEach(n -> n.setCategoryId(null));
        categoryRepository.deleteById(id);
    }
}
