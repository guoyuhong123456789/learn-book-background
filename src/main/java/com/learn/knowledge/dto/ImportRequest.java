package com.learn.knowledge.dto;

import java.util.List;

public record ImportRequest(
        List<NoteRequest> notes,
        List<CategoryDto> categories,
        List<TagDto> tags,
        String mode) {

    public String modeOrDefault() {
        return mode == null || mode.isBlank() ? "merge" : mode;
    }
}
