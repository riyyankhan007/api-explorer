package io.apiexplorer.server.dto;

public record MediaTypeDto(
        String contentType,
        String schemaType,
        String schemaRef,
        String itemType,
        String itemSchemaRef
) {
}