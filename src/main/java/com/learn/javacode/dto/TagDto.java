package com.learn.javacode.dto;

import com.learn.javacode.entity.Tag;

public record TagDto(String id, String name, String color) {
    public static TagDto from(Tag t) {
        return new TagDto(t.getId(), t.getName(), t.getColor());
    }
}
