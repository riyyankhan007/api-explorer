package io.apiexplorer.server.dto;

import java.util.List;

public record ApiResponseDto(
        String statusCode,
        String description,
        List<MediaTypeDto> content
) {
}