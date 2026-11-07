package com.learn.knowledge.dto;

public record HealthResponse(
        String status,
        String database,
        long notes,
        long categories,
        long tags) {
}
