package com.learn.knowledge.dto;

import java.time.Instant;
import java.util.List;

public record NoteRequest(
        String id,
        String title,
        String content,
        String categoryId,
        List<String> tagIds,
        Boolean starred,
        Instant createdAt,
        Instant updatedAt) {
}
