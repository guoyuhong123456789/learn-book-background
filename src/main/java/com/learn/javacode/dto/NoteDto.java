package com.learn.javacode.dto;

import com.learn.javacode.entity.Note;

import java.time.Instant;
import java.util.List;

public record NoteDto(
        String id,
        String title,
        String content,
        String categoryId,
        List<String> tagIds,
        boolean starred,
        Instant createdAt,
        Instant updatedAt
) {
    public static NoteDto from(Note note) {
        List<String> ids = note.getTags().stream().map(t -> t.getId()).sorted().toList();
        return new NoteDto(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCategoryId(),
                ids,
                note.isStarred(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
