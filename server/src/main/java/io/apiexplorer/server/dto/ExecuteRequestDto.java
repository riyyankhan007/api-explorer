package io.apiexplorer.server.dto;

import java.util.Map;

public record ExecuteRequestDto(

        String method,

        String url,

        Map<String, String> headers,

        String body,

        AuthDto auth

) {
}