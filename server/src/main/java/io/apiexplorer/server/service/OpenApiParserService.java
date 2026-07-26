package io.apiexplorer.server.service;

import io.apiexplorer.server.dto.EndpointDto;
import io.apiexplorer.server.dto.ParseSpecResponse;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OpenApiParserService {

    public ParseSpecResponse parse(String spec) {

        SwaggerParseResult result =
                new OpenAPIV3Parser().readContents(spec);

        OpenAPI openAPI = result.getOpenAPI();

        if (openAPI == null) {
            throw new IllegalArgumentException(
                    "Invalid OpenAPI specification: " +
                            String.join(", ", result.getMessages())
            );
        }

        String title = openAPI.getInfo() != null
                ? openAPI.getInfo().getTitle()
                : null;

        String version = openAPI.getInfo() != null
                ? openAPI.getInfo().getVersion()
                : null;

        String description = openAPI.getInfo() != null
                ? openAPI.getInfo().getDescription()
                : null;

        List<EndpointDto> endpoints = new ArrayList<>();

        if (openAPI.getPaths() != null) {

            openAPI.getPaths().forEach((path, pathItem) -> {

                for (Map.Entry<PathItem.HttpMethod, Operation> entry
                        : pathItem.readOperationsMap().entrySet()) {

                    PathItem.HttpMethod method = entry.getKey();
                    Operation operation = entry.getValue();

                    endpoints.add(
                            new EndpointDto(
                                    method.name(),
                                    path,
                                    operation.getSummary(),
                                    operation.getDescription(),
                                    operation.getTags() != null
                                            ? operation.getTags()
                                            : List.of()
                            )
                    );
                }
            });
        }

        return new ParseSpecResponse(
                title,
                version,
                description,
                endpoints
        );
    }
}