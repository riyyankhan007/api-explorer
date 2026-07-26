package io.apiexplorer.server.dto;

import java.util.List;

public record SchemaPropertyDto(
        String name,
        String type,
        String format,
        String description,
        boolean required,
        String schemaRef,
        List<String> enumValues,
        String itemType,
        String itemSchemaRef,
        List<SchemaPropertyDto> properties
) {
}