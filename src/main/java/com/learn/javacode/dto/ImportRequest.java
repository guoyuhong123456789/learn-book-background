package com.learn.javacode.dto;

import java.util.List;

public record ImportRequest(
        List<NoteRequest> notes,
        List<CategoryRequest> categories,
        List<TagRequest> tags,
        String mode
) {
}
