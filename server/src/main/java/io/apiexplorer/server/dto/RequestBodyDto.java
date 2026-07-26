package io.apiexplorer.server.dto;

import java.util.List;

public record RequestBodyDto(
        boolean required,
        String description,
        List<MediaTypeDto> content
) {
}