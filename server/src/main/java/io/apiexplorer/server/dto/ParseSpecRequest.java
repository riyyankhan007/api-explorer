package io.apiexplorer.server.dto;

import jakarta.validation.constraints.NotBlank;

public record ParseSpecRequest(

        @NotBlank(message = "OpenAPI specification cannot be empty")
        String spec

) {
}