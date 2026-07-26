package io.apiexplorer.server.controller;

import io.apiexplorer.server.dto.ParseSpecRequest;
import io.apiexplorer.server.dto.ParseSpecResponse;
import io.apiexplorer.server.service.OpenApiParserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/specs")
public class SpecController {

    private final OpenApiParserService parserService;

    public SpecController(OpenApiParserService parserService) {
        this.parserService = parserService;
    }

    @PostMapping("/parse")
    public ResponseEntity<ParseSpecResponse> parseSpec(
            @Valid @RequestBody ParseSpecRequest request) {

        ParseSpecResponse response =
                parserService.parse(request.spec());

        return ResponseEntity.ok(response);
    }
}