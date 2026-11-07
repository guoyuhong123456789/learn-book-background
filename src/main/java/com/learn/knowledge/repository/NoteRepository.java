package com.learn.knowledge.repository;

import com.learn.knowledge.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, String> {

    List<Note> findAllByOrderByUpdatedAtDesc();

    List<Note> findByCategoryId(String categoryId);

    List<Note> findByTagsId(String tagId);

    long countByCategoryId(String categoryId);
}
