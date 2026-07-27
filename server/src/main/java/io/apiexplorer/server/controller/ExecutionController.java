package io.apiexplorer.server.controller;

import io.apiexplorer.server.dto.ExecuteRequestDto;
import io.apiexplorer.server.dto.ExecuteResponseDto;
import io.apiexplorer.server.service.ApiExecutionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ExecutionController {

    private final ApiExecutionService apiExecutionService;

    public ExecutionController(
            ApiExecutionService apiExecutionService
    ) {
        this.apiExecutionService = apiExecutionService;
    }

    @PostMapping("/execute")
    public ResponseEntity<ExecuteResponseDto> execute(
            @RequestBody ExecuteRequestDto request
    ) {

        ExecuteResponseDto response =
                apiExecutionService.execute(request);

        return ResponseEntity.ok(response);
    }
}