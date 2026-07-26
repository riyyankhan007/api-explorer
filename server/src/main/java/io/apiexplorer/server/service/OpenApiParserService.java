package io.apiexplorer.server.service;

import io.apiexplorer.server.dto.ApiResponseDto;
import io.apiexplorer.server.dto.EndpointDto;
import io.apiexplorer.server.dto.MediaTypeDto;
import io.apiexplorer.server.dto.ParameterDto;
import io.apiexplorer.server.dto.ParseSpecResponse;
import io.apiexplorer.server.dto.RequestBodyDto;
import io.apiexplorer.server.dto.SchemaDto;
import io.apiexplorer.server.dto.SchemaPropertyDto;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;

import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.SwaggerParseResult;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OpenApiParserService {

    public ParseSpecResponse parse(String spec) {

        /*
         * -------------------------
         * PARSE OPENAPI SPEC
         * -------------------------
         */

        SwaggerParseResult result =
                new OpenAPIV3Parser().readContents(spec);

        OpenAPI openAPI = result.getOpenAPI();

        if (openAPI == null) {
            throw new IllegalArgumentException(
                    "Invalid OpenAPI specification: " +
                            String.join(", ", result.getMessages())
            );
        }

        /*
         * -------------------------
         * API METADATA
         * -------------------------
         */

        String title = openAPI.getInfo() != null
                ? openAPI.getInfo().getTitle()
                : null;

        String version = openAPI.getInfo() != null
                ? openAPI.getInfo().getVersion()
                : null;

        String description = openAPI.getInfo() != null
                ? openAPI.getInfo().getDescription()
                : null;

        /*
         * -------------------------
         * ENDPOINTS
         * -------------------------
         */

        List<EndpointDto> endpoints = new ArrayList<>();

        if (openAPI.getPaths() != null) {

            openAPI.getPaths().forEach((path, pathItem) -> {

                for (Map.Entry<PathItem.HttpMethod, Operation> entry
                        : pathItem.readOperationsMap().entrySet()) {

                    PathItem.HttpMethod method = entry.getKey();
                    Operation operation = entry.getValue();

                    /*
                     * -------------------------
                     * PARAMETERS
                     * -------------------------
                     */

                    List<ParameterDto> parameters =
                            new ArrayList<>();

                    if (operation.getParameters() != null) {

                        for (Parameter parameter
                                : operation.getParameters()) {

                            String type = null;

                            if (parameter.getSchema() != null) {
                                type = parameter
                                        .getSchema()
                                        .getType();
                            }

                            parameters.add(
                                    new ParameterDto(
                                            parameter.getName(),
                                            parameter.getIn(),
                                            type,
                                            Boolean.TRUE.equals(
                                                    parameter.getRequired()
                                            ),
                                            parameter.getDescription()
                                    )
                            );
                        }
                    }

                    /*
                     * -------------------------
                     * REQUEST BODY
                     * -------------------------
                     */

                    RequestBodyDto requestBodyDto = null;

                    RequestBody requestBody =
                            operation.getRequestBody();

                    if (requestBody != null) {

                        List<MediaTypeDto> contentTypes =
                                new ArrayList<>();

                        Content content =
                                requestBody.getContent();

                        if (content != null) {

                            content.forEach(
                                    (contentType, mediaType) -> {

                                        Schema<?> schema =
                                                mediaType.getSchema();

                                        String schemaType = null;
                                        String schemaRef = null;

                                        if (schema != null) {
                                            schemaType =
                                                    schema.getType();

                                            schemaRef =
                                                    schema.get$ref();
                                        }

                                        contentTypes.add(
                                                new MediaTypeDto(
                                                        contentType,
                                                        schemaType,
                                                        schemaRef
                                                )
                                        );
                                    }
                            );
                        }

                        requestBodyDto =
                                new RequestBodyDto(
                                        Boolean.TRUE.equals(
                                                requestBody.getRequired()
                                        ),
                                        requestBody.getDescription(),
                                        contentTypes
                                );
                    }

                    /*
                     * -------------------------
                     * RESPONSES
                     * -------------------------
                     */

                    List<ApiResponseDto> responses =
                            new ArrayList<>();

                    if (operation.getResponses() != null) {

                        operation.getResponses().forEach(
                                (statusCode, apiResponse) -> {

                                    List<MediaTypeDto> responseContent =
                                            new ArrayList<>();

                                    Content content =
                                            apiResponse.getContent();

                                    if (content != null) {

                                        content.forEach(
                                                (contentType, mediaType) -> {

                                                    Schema<?> schema =
                                                            mediaType.getSchema();

                                                    String schemaType = null;
                                                    String schemaRef = null;

                                                    if (schema != null) {
                                                        schemaType =
                                                                schema.getType();

                                                        schemaRef =
                                                                schema.get$ref();
                                                    }

                                                    responseContent.add(
                                                            new MediaTypeDto(
                                                                    contentType,
                                                                    schemaType,
                                                                    schemaRef
                                                            )
                                                    );
                                                }
                                        );
                                    }

                                    responses.add(
                                            new ApiResponseDto(
                                                    statusCode,
                                                    apiResponse.getDescription(),
                                                    responseContent
                                            )
                                    );
                                }
                        );
                    }

                    /*
                     * -------------------------
                     * BUILD ENDPOINT
                     * -------------------------
                     */

                    EndpointDto endpoint =
                            new EndpointDto(
                                    method.name(),
                                    path,
                                    operation.getSummary(),
                                    operation.getDescription(),
                                    operation.getTags() != null
                                            ? operation.getTags()
                                            : List.of(),
                                    parameters,
                                    requestBodyDto,
                                    responses
                            );

                    endpoints.add(endpoint);
                }
            });
        }

        /*
         * -------------------------
         * COMPONENT SCHEMAS
         * -------------------------
         */

        List<SchemaDto> schemas = new ArrayList<>();

        if (openAPI.getComponents() != null
                && openAPI.getComponents().getSchemas() != null) {

            for (Map.Entry<String, Schema> schemaEntry
                    : openAPI.getComponents()
                    .getSchemas()
                    .entrySet()) {

                String schemaName =
                        schemaEntry.getKey();

                Schema<?> componentSchema =
                        schemaEntry.getValue();

                List<SchemaPropertyDto> properties =
                        new ArrayList<>();

                if (componentSchema.getProperties() != null) {

                    for (Map.Entry<?, ?> propertyEntry
                            : componentSchema
                            .getProperties()
                            .entrySet()) {

                        String propertyName =
                                String.valueOf(
                                        propertyEntry.getKey()
                                );

                        Object propertyValue =
                                propertyEntry.getValue();

                        if (!(propertyValue
                                instanceof Schema<?> propertySchema)) {
                            continue;
                        }

                        /*
                         * -------------------------
                         * REQUIRED
                         * -------------------------
                         */

                        boolean required =
                                componentSchema.getRequired() != null
                                        && componentSchema
                                        .getRequired()
                                        .contains(propertyName);

                        /*
                         * -------------------------
                         * BASIC PROPERTY INFO
                         * -------------------------
                         */

                        String propertyType =
                                propertySchema.getType();

                        String format =
                                propertySchema.getFormat();

                        String propertyDescription =
                                propertySchema.getDescription();

                        String schemaRef =
                                propertySchema.get$ref();

                        /*
                         * -------------------------
                         * ENUM VALUES
                         * -------------------------
                         */

                        List<String> enumValues =
                                new ArrayList<>();

                        if (propertySchema.getEnum() != null) {

                            for (Object enumValue
                                    : propertySchema.getEnum()) {

                                enumValues.add(
                                        String.valueOf(enumValue)
                                );
                            }
                        }

                        /*
                         * -------------------------
                         * ARRAY ITEMS
                         * -------------------------
                         *
                         * Example:
                         *
                         * tags:
                         *   type: array
                         *   items:
                         *     type: string
                         *
                         * OR:
                         *
                         * users:
                         *   type: array
                         *   items:
                         *     $ref: '#/components/schemas/User'
                         */

                        String itemType = null;
                        String itemSchemaRef = null;

                        if ("array".equals(propertyType)
                                && propertySchema.getItems() != null) {

                            Schema<?> itemSchema =
                                    propertySchema.getItems();

                            itemType =
                                    itemSchema.getType();

                            itemSchemaRef =
                                    itemSchema.get$ref();
                        }

                        /*
                         * -------------------------
                         * BUILD PROPERTY
                         * -------------------------
                         */

                        SchemaPropertyDto property =
                                new SchemaPropertyDto(
                                        propertyName,
                                        propertyType,
                                        format,
                                        propertyDescription,
                                        required,
                                        schemaRef,
                                        enumValues,
                                        itemType,
                                        itemSchemaRef
                                );

                        properties.add(property);
                    }
                }

                /*
                 * -------------------------
                 * BUILD COMPONENT SCHEMA
                 * -------------------------
                 */

                SchemaDto schemaDto =
                        new SchemaDto(
                                schemaName,
                                componentSchema.getType(),
                                componentSchema.getDescription(),
                                properties
                        );

                schemas.add(schemaDto);
            }
        }

        /*
         * -------------------------
         * BUILD RESPONSE
         * -------------------------
         */

        return new ParseSpecResponse(
                title,
                version,
                description,
                endpoints,
                schemas
        );
    }
}