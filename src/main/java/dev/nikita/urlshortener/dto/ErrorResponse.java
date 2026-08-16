package dev.nikita.urlshortener.dto;

public record ErrorResponse(
        int status,
        String message
) {
}