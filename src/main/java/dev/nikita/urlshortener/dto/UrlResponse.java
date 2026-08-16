package dev.nikita.urlshortener.dto;

import java.time.LocalDateTime;

public record UrlResponse(
        Long id,
        String originalUrl,
        String shortCode,
        LocalDateTime createdAt,
        Integer clickCount
) {
}
