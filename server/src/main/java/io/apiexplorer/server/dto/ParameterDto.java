package io.apiexplorer.server.dto;

public record ParameterDto(
        String name,
        String in,
        String type,
        String format,
        String schemaRef,
        boolean required,
        String description
) {
}