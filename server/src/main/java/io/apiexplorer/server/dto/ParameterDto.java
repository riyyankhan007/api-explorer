package io.apiexplorer.server.dto;

public record ParameterDto(
        String name,
        String in,
        String type,
        boolean required,
        String description
) {
}