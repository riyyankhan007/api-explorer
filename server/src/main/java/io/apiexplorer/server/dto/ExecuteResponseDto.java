package io.apiexplorer.server.dto;

import java.util.List;
import java.util.Map;

public record ExecuteResponseDto(
        int status,
        Map<String, List<String>> headers,
        String body,
        long durationMs
) {
}