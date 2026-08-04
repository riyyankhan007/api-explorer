package io.apiexplorer.server.dto;

public record SecuritySchemeDto(
        String type,
        String scheme,
        String name,
        String in
) {
}