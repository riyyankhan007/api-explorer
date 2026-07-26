package io.apiexplorer.server.controller;

import io.apiexplorer.server.exception.GlobalExceptionHandler;
import io.apiexplorer.server.service.OpenApiParserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SpecController.class)
@Import(GlobalExceptionHandler.class)
class SpecControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OpenApiParserService parserService;

    @Test
    void shouldReturnOkForValidSpecification() throws Exception {

        String requestBody = """
                {
                  "spec": "openapi: 3.0.3"
                }
                """;

        when(parserService.parse(anyString()))
                .thenReturn(null);

        mockMvc.perform(
                        post("/api/v1/specs/parse")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectBlankSpecification() throws Exception {

        String requestBody = """
                {
                  "spec": ""
                }
                """;

        mockMvc.perform(
                        post("/api/v1/specs/parse")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.spec")
                                .value(
                                        "OpenAPI specification must not be blank"
                                )
                );
    }

    @Test
    void shouldRejectMissingSpecification() throws Exception {

        String requestBody = """
                {}
                """;

        mockMvc.perform(
                        post("/api/v1/specs/parse")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.spec")
                                .value(
                                        "OpenAPI specification must not be blank"
                                )
                );
    }

    @Test
    void shouldReturnBadRequestForInvalidOpenApiSpecification()
            throws Exception {

        String requestBody = """
                {
                  "spec": "invalid openapi"
                }
                """;

        when(parserService.parse("invalid openapi"))
                .thenThrow(
                        new IllegalArgumentException(
                                "Invalid OpenAPI specification: invalid document"
                        )
                );

        mockMvc.perform(
                        post("/api/v1/specs/parse")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error")
                                .value(
                                        "Invalid OpenAPI specification"
                                )
                )
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Invalid OpenAPI specification: invalid document"
                                )
                );
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        String malformedJson =
                """
                {
                  "spec":
                """;

        mockMvc.perform(
                        post("/api/v1/specs/parse")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(malformedJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.error")
                                .value("Invalid request body")
                )
                .andExpect(
                        jsonPath("$.message")
                                .value(
                                        "Request body must contain valid JSON"
                                )
                );
    }
}