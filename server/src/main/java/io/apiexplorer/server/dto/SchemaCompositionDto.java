package io.apiexplorer.server.dto;

import java.util.List;

public record SchemaCompositionDto(
        List<String> allOf,
        List<String> oneOf,
        List<String> anyOf
) {
}