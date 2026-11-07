package com.learn.knowledge.dto;

import java.time.Instant;
import java.util.List;

public record NoteResponse(
        String id,
        String title,
        String content,
        String categoryId,
        List<String> tagIds,
        boolean starred,
        Instant createdAt,
        Instant updatedAt) {
}
