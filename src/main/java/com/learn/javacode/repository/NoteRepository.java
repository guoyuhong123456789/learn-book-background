package com.learn.javacode.repository;

import com.learn.javacode.entity.Note;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, String> {

    @Override
    @EntityGraph(attributePaths = "tags")
    List<Note> findAll();

    @Override
    @EntityGraph(attributePaths = "tags")
    Optional<Note> findById(String id);

    List<Note> findByCategoryId(String categoryId);
}
