package io.apiexplorer.server.dto;

import java.util.List;

public record ParseSpecResponse(
        String title,
        String version,
        String description,
        List<EndpointDto> endpoints,
        List<SchemaDto> schemas
) {
}
