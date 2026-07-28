package io.apiexplorer.server.service;

import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.apiexplorer.server.dto.SecuritySchemeDto;
import io.apiexplorer.server.dto.ApiResponseDto;
import io.apiexplorer.server.dto.EndpointDto;
import io.apiexplorer.server.dto.MediaTypeDto;
import io.apiexplorer.server.dto.ParameterDto;
import io.apiexplorer.server.dto.ParseSpecResponse;
import io.apiexplorer.server.dto.RequestBodyDto;
import io.apiexplorer.server.dto.SchemaCompositionDto;
import io.apiexplorer.server.dto.SchemaDto;
import io.apiexplorer.server.dto.SchemaPropertyDto;
import io.apiexplorer.server.dto.ServerDto;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;

import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.SwaggerParseResult;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OpenApiParserService {

    public ParseSpecResponse parse(String spec) {

        if (spec == null || spec.isBlank()) {
            throw new IllegalArgumentException(
                    "OpenAPI specification must not be blank"
            );
        }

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

        /*
         * =========================================================
         * SERVERS
         * =========================================================
         */

        List<ServerDto> servers = new ArrayList<>();

        if (openAPI.getServers() != null) {

            openAPI.getServers().forEach(server -> {

                if (server != null && server.getUrl() != null) {

                    servers.add(
                            new ServerDto(
                                    server.getUrl(),
                                    server.getDescription()
                            )
                    );
                }
            });
        }

        /*
         * =========================================================
         * ENDPOINTS
         * =========================================================
         */

        List<EndpointDto> endpoints = new ArrayList<>();

        if (openAPI.getPaths() != null) {

            openAPI.getPaths().forEach((path, pathItem) -> {

                for (Map.Entry<PathItem.HttpMethod, Operation> entry
                        : pathItem.readOperationsMap().entrySet()) {

                    PathItem.HttpMethod method =
                            entry.getKey();

                    Operation operation =
                            entry.getValue();

                    /*
                     * PARAMETERS
                     */

                    List<ParameterDto> parameters =
                            new ArrayList<>();

                    if (operation.getParameters() != null) {

                        for (Parameter parameter
                                : operation.getParameters()) {

                            String type = null;
                            String format = null;
                            String schemaRef = null;

                            if (parameter.getSchema() != null) {

                                Schema<?> parameterSchema =
                                        parameter.getSchema();

                                type =
                                        parameterSchema.getType();

                                format =
                                        parameterSchema.getFormat();

                                schemaRef =
                                        parameterSchema.get$ref();
                            }

                            parameters.add(
                                    new ParameterDto(
                                            parameter.getName(),
                                            parameter.getIn(),
                                            type,
                                            format,
                                            schemaRef,
                                            Boolean.TRUE.equals(
                                                    parameter.getRequired()
                                            ),
                                            parameter.getDescription()
                                    )
                            );
                        }
                    }

                    /*
                     * REQUEST BODY
                     */

                    RequestBodyDto requestBodyDto = null;

                    RequestBody requestBody =
                            operation.getRequestBody();

                    if (requestBody != null) {

                        List<MediaTypeDto> contentTypes =
                                parseContent(
                                        requestBody.getContent()
                                );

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
                     * RESPONSES
                     */

                    List<ApiResponseDto> responses =
                            new ArrayList<>();

                    if (operation.getResponses() != null) {

                        operation.getResponses().forEach(
                                (statusCode, apiResponse) -> {

                                    List<MediaTypeDto> responseContent =
                                            parseContent(
                                                    apiResponse.getContent()
                                            );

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
                    List<SecuritySchemeDto> securitySchemes =
                            new ArrayList<>();

                    List<SecurityRequirement> requirements =
                            operation.getSecurity() != null
                                    ? operation.getSecurity()
                                    : openAPI.getSecurity();

                    if (requirements != null
                            && openAPI.getComponents() != null
                            && openAPI.getComponents().getSecuritySchemes() != null) {

                        Map<String, SecurityScheme> availableSchemes =
                                openAPI.getComponents().getSecuritySchemes();

                        for (SecurityRequirement requirement : requirements) {

                            for (String schemeName : requirement.keySet()) {

                                SecurityScheme scheme =
                                        availableSchemes.get(schemeName);

                                if (scheme != null) {

                                    securitySchemes.add(
                                            new SecuritySchemeDto(
                                                    scheme.getType() != null
                                                            ? scheme.getType().toString()
                                                            : null,
                                                    scheme.getScheme(),
                                                    scheme.getName(),
                                                    scheme.getIn() != null
                                                            ? scheme.getIn().toString()
                                                            : null
                                            )
                                    );
                                }
                            }
                        }
                    }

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
                                    responses,
                                    securitySchemes
                            );

                    endpoints.add(endpoint);
                }
            });
        }

        /*
         * =========================================================
         * COMPONENT SCHEMAS
         * =========================================================
         */

        List<SchemaDto> schemas =
                new ArrayList<>();

        Map<String, Schema> componentSchemas = null;

        if (openAPI.getComponents() != null) {
            componentSchemas =
                    openAPI.getComponents().getSchemas();
        }

        if (componentSchemas != null) {

            for (Map.Entry<String, Schema> schemaEntry
                    : componentSchemas.entrySet()) {

                String schemaName =
                        schemaEntry.getKey();

                Schema<?> componentSchema =
                        schemaEntry.getValue();

                Set<String> resolvingSchemas =
                        new HashSet<>();

                resolvingSchemas.add(schemaName);

                List<SchemaPropertyDto> properties =
                        parseSchemaProperties(
                                componentSchema,
                                componentSchemas,
                                resolvingSchemas
                        );

                SchemaCompositionDto composition =
                        parseComposition(componentSchema);

                SchemaDto schemaDto =
                        new SchemaDto(
                                schemaName,
                                determineSchemaType(componentSchema),
                                componentSchema.getDescription(),
                                properties,
                                composition
                        );

                schemas.add(schemaDto);
            }
        }

        return new ParseSpecResponse(
                title,
                version,
                description,
                servers,
                endpoints,
                schemas
        );
    }

    /*
     * =========================================================
     * CONTENT
     * =========================================================
     */

    private List<MediaTypeDto> parseContent(
            Content content
    ) {

        List<MediaTypeDto> contentTypes =
                new ArrayList<>();

        if (content == null) {
            return contentTypes;
        }

        content.forEach(
                (contentType, mediaType) -> {

                    Schema<?> schema =
                            mediaType.getSchema();

                    String schemaType = null;
                    String schemaRef = null;
                    String itemType = null;
                    String itemSchemaRef = null;

                    if (schema != null) {

                        schemaType =
                                schema.getType();

                        schemaRef =
                                schema.get$ref();

                        /*
                         * ARRAY CONTENT
                         */

                        if ("array".equals(schemaType)
                                && schema.getItems() != null) {

                            Schema<?> itemSchema =
                                    schema.getItems();

                            itemType =
                                    itemSchema.getType();

                            itemSchemaRef =
                                    itemSchema.get$ref();
                        }
                    }

                    contentTypes.add(
                            new MediaTypeDto(
                                    contentType,
                                    schemaType,
                                    schemaRef,
                                    itemType,
                                    itemSchemaRef
                            )
                    );
                }
        );

        return contentTypes;
    }

    /*
     * =========================================================
     * SCHEMA PROPERTY PARSING
     * =========================================================
     */

    private List<SchemaPropertyDto> parseSchemaProperties(
            Schema<?> schema,
            Map<String, Schema> componentSchemas,
            Set<String> resolvingSchemas
    ) {

        List<SchemaPropertyDto> properties =
                new ArrayList<>();

        if (schema == null) {
            return properties;
        }

        properties.addAll(
                parseProperties(
                        schema,
                        componentSchemas,
                        resolvingSchemas
                )
        );

        /*
         * ALLOF INHERITANCE
         */

        if (schema.getAllOf() != null) {

            for (Schema<?> allOfSchema
                    : schema.getAllOf()) {

                if (allOfSchema == null) {
                    continue;
                }

                String schemaRef =
                        allOfSchema.get$ref();

                if (schemaRef != null) {

                    String referencedSchemaName =
                            extractSchemaName(schemaRef);

                    if (referencedSchemaName != null
                            && componentSchemas != null
                            && componentSchemas.containsKey(
                            referencedSchemaName
                    )
                            && !resolvingSchemas.contains(
                            referencedSchemaName
                    )) {

                        Set<String> nextResolvingSchemas =
                                new HashSet<>(
                                        resolvingSchemas
                                );

                        nextResolvingSchemas.add(
                                referencedSchemaName
                        );

                        Schema<?> referencedSchema =
                                componentSchemas.get(
                                        referencedSchemaName
                                );

                        properties.addAll(
                                parseSchemaProperties(
                                        referencedSchema,
                                        componentSchemas,
                                        nextResolvingSchemas
                                )
                        );
                    }

                } else {

                    properties.addAll(
                            parseSchemaProperties(
                                    allOfSchema,
                                    componentSchemas,
                                    new HashSet<>(
                                            resolvingSchemas
                                    )
                            )
                    );
                }
            }
        }

        return properties;
    }

    /*
     * =========================================================
     * NORMAL / NESTED PROPERTY PARSING
     * =========================================================
     */

    private List<SchemaPropertyDto> parseProperties(
            Schema<?> parentSchema,
            Map<String, Schema> componentSchemas,
            Set<String> resolvingSchemas
    ) {

        List<SchemaPropertyDto> properties =
                new ArrayList<>();

        if (parentSchema == null
                || parentSchema.getProperties() == null) {

            return properties;
        }

        for (Map.Entry<?, ?> propertyEntry
                : parentSchema.getProperties().entrySet()) {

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

            boolean required =
                    parentSchema.getRequired() != null
                            && parentSchema
                            .getRequired()
                            .contains(propertyName);

            String propertyType =
                    propertySchema.getType();

            String format =
                    propertySchema.getFormat();

            String propertyDescription =
                    propertySchema.getDescription();

            String schemaRef =
                    propertySchema.get$ref();

            /*
             * ENUM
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
             * ARRAY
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

            List<SchemaPropertyDto> nestedProperties =
                    new ArrayList<>();

            /*
             * INLINE OBJECT
             */

            if ("object".equals(propertyType)
                    && propertySchema.getProperties() != null) {

                nestedProperties =
                        parseSchemaProperties(
                                propertySchema,
                                componentSchemas,
                                new HashSet<>(
                                        resolvingSchemas
                                )
                        );
            }

            /*
             * DIRECT $REF
             */

            if (schemaRef != null) {

                String referencedSchemaName =
                        extractSchemaName(schemaRef);

                if (referencedSchemaName != null
                        && componentSchemas != null
                        && componentSchemas.containsKey(
                        referencedSchemaName
                )
                        && !resolvingSchemas.contains(
                        referencedSchemaName
                )) {

                    Set<String> nextResolvingSchemas =
                            new HashSet<>(
                                    resolvingSchemas
                            );

                    nextResolvingSchemas.add(
                            referencedSchemaName
                    );

                    Schema<?> referencedSchema =
                            componentSchemas.get(
                                    referencedSchemaName
                            );

                    nestedProperties =
                            parseSchemaProperties(
                                    referencedSchema,
                                    componentSchemas,
                                    nextResolvingSchemas
                            );

                    if (propertyType == null) {
                        propertyType =
                                determineSchemaType(
                                        referencedSchema
                                );
                    }
                }
            }

            /*
             * ARRAY<$REF>
             */

            if ("array".equals(propertyType)
                    && itemSchemaRef != null) {

                String referencedSchemaName =
                        extractSchemaName(
                                itemSchemaRef
                        );

                if (referencedSchemaName != null
                        && componentSchemas != null
                        && componentSchemas.containsKey(
                        referencedSchemaName
                )
                        && !resolvingSchemas.contains(
                        referencedSchemaName
                )) {

                    Set<String> nextResolvingSchemas =
                            new HashSet<>(
                                    resolvingSchemas
                            );

                    nextResolvingSchemas.add(
                            referencedSchemaName
                    );

                    Schema<?> referencedSchema =
                            componentSchemas.get(
                                    referencedSchemaName
                            );

                    nestedProperties =
                            parseSchemaProperties(
                                    referencedSchema,
                                    componentSchemas,
                                    nextResolvingSchemas
                            );
                }
            }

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
                            itemSchemaRef,
                            nestedProperties
                    );

            properties.add(property);
        }

        return properties;
    }

    /*
     * =========================================================
     * COMPOSITION
     * =========================================================
     */

    private SchemaCompositionDto parseComposition(
            Schema<?> schema
    ) {

        List<String> allOf =
                extractCompositionRefs(
                        schema != null
                                ? schema.getAllOf()
                                : null
                );

        List<String> oneOf =
                extractCompositionRefs(
                        schema != null
                                ? schema.getOneOf()
                                : null
                );

        List<String> anyOf =
                extractCompositionRefs(
                        schema != null
                                ? schema.getAnyOf()
                                : null
                );

        return new SchemaCompositionDto(
                allOf,
                oneOf,
                anyOf
        );
    }

    private List<String> extractCompositionRefs(
            List<Schema> schemas
    ) {

        List<String> references =
                new ArrayList<>();

        if (schemas == null) {
            return references;
        }

        for (Schema<?> schema : schemas) {

            if (schema != null
                    && schema.get$ref() != null) {

                references.add(
                        schema.get$ref()
                );
            }
        }

        return references;
    }

    /*
     * =========================================================
     * DETERMINE SCHEMA TYPE
     * =========================================================
     */

    private String determineSchemaType(
            Schema<?> schema
    ) {

        if (schema == null) {
            return null;
        }

        if (schema.getType() != null) {
            return schema.getType();
        }

        if (schema.getProperties() != null
                || schema.getAllOf() != null) {

            return "object";
        }

        return null;
    }

    /*
     * =========================================================
     * $REF NAME EXTRACTION
     * =========================================================
     */

    private String extractSchemaName(
            String schemaRef
    ) {

        if (schemaRef == null
                || schemaRef.isBlank()) {

            return null;
        }

        String prefix =
                "#/components/schemas/";

        if (!schemaRef.startsWith(prefix)) {
            return null;
        }

        String schemaName =
                schemaRef.substring(
                        prefix.length()
                );

        return schemaName.isBlank()
                ? null
                : schemaName;
    }
}