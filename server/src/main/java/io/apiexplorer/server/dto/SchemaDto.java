package io.apiexplorer.server.dto;

import java.util.List;

public record SchemaDto(
        String name,
        String type,
        String description,
        List<SchemaPropertyDto> properties,
        SchemaCompositionDto composition
) {
}