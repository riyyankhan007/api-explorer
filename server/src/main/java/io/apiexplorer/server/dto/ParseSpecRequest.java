package io.apiexplorer.server.dto;

import jakarta.validation.constraints.NotBlank;

public record ParseSpecRequest(

        @NotBlank(message = "OpenAPI specification must not be blank")
        String spec

) {
}