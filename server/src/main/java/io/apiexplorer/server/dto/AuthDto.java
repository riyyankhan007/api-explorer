package io.apiexplorer.server.dto;

public record AuthDto(

        AuthType type,

        String token,

        String username,

        String password,

        String apiKeyName,

        String apiKeyValue

) {
}