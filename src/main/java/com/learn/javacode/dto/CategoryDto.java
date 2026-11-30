package com.learn.javacode.dto;

import com.learn.javacode.entity.Category;

public record CategoryDto(String id, String name, String color) {
    public static CategoryDto from(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getColor());
    }
}
