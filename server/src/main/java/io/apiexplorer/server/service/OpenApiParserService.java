package io.apiexplorer.server.service;

import io.apiexplorer.server.dto.EndpointDto;
import io.apiexplorer.server.dto.ParameterDto;
import io.apiexplorer.server.dto.ParseSpecResponse;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OpenApiParserService {

    public ParseSpecResponse parse(String spec) {

        // Parse the raw OpenAPI YAML/JSON
        SwaggerParseResult result =
                new OpenAPIV3Parser().readContents(spec);

        OpenAPI openAPI = result.getOpenAPI();

        // Reject invalid OpenAPI specifications
        if (openAPI == null) {
            throw new IllegalArgumentException(
                    "Invalid OpenAPI specification: " +
                            String.join(", ", result.getMessages())
            );
        }

        // Extract general API information
        String title = openAPI.getInfo() != null
                ? openAPI.getInfo().getTitle()
                : null;

        String version = openAPI.getInfo() != null
                ? openAPI.getInfo().getVersion()
                : null;

        String description = openAPI.getInfo() != null
                ? openAPI.getInfo().getDescription()
                : null;

        // All parsed endpoints will be stored here
        List<EndpointDto> endpoints = new ArrayList<>();

        // Parse paths only if they exist
        if (openAPI.getPaths() != null) {

            openAPI.getPaths().forEach((path, pathItem) -> {

                // A path can contain GET, POST, PUT, DELETE, etc.
                for (Map.Entry<PathItem.HttpMethod, Operation> entry
                        : pathItem.readOperationsMap().entrySet()) {

                    PathItem.HttpMethod method = entry.getKey();
                    Operation operation = entry.getValue();

                    /*
                     * Parameters belong to THIS specific endpoint.
                     *
                     * Example:
                     *
                     * GET /users/{id}
                     *
                     * id -> path parameter
                     * includeDetails -> query parameter
                     */
                    List<ParameterDto> parameters = new ArrayList<>();

                    if (operation.getParameters() != null) {

                        for (Parameter parameter
                                : operation.getParameters()) {

                            String type = null;

                            if (parameter.getSchema() != null) {
                                type = parameter
                                        .getSchema()
                                        .getType();
                            }

                            ParameterDto parameterDto =
                                    new ParameterDto(
                                            parameter.getName(),
                                            parameter.getIn(),
                                            type,
                                            Boolean.TRUE.equals(
                                                    parameter.getRequired()
                                            ),
                                            parameter.getDescription()
                                    );

                            parameters.add(parameterDto);
                        }
                    }

                    // Build our normalized endpoint representation
                    EndpointDto endpoint =
                            new EndpointDto(
                                    method.name(),
                                    path,
                                    operation.getSummary(),
                                    operation.getDescription(),
                                    operation.getTags() != null
                                            ? operation.getTags()
                                            : List.of(),
                                    parameters
                            );

                    endpoints.add(endpoint);
                }
            });
        }

        // Return our normalized API specification
        return new ParseSpecResponse(
                title,
                version,
                description,
                endpoints
        );
    }
}