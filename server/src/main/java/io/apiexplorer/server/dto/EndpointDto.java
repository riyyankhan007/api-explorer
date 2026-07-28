package io.apiexplorer.server.dto;

import java.util.List;

public record EndpointDto(
        String method,
        String path,
        String summary,
        String description,
        List<String> tags,
        List<ParameterDto> parameters,
        RequestBodyDto requestBody,
        List<ApiResponseDto> responses,
        List<SecuritySchemeDto> security
) {
}