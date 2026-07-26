package io.apiexplorer.server.service;

import io.apiexplorer.server.dto.EndpointDto;
import io.apiexplorer.server.dto.ParseSpecResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiParserServiceTest {

    private OpenApiParserService parserService;

    @BeforeEach
    void setUp() {
        parserService = new OpenApiParserService();
    }

    @Test
    void shouldParseApiMetadataAndEndpoint() {

        String spec = """
                openapi: 3.0.3

                info:
                  title: User API
                  version: 1.0.0
                  description: API for managing users

                paths:
                  /users:
                    get:
                      summary: Get users
                      description: Returns all users
                      tags:
                        - Users
                      responses:
                        '200':
                          description: Success
                """;

        ParseSpecResponse response =
                parserService.parse(spec);

        assertNotNull(response);

        assertEquals(
                "User API",
                response.title()
        );

        assertEquals(
                "1.0.0",
                response.version()
        );

        assertEquals(
                "API for managing users",
                response.description()
        );

        assertNotNull(response.endpoints());
        assertEquals(1, response.endpoints().size());

        EndpointDto endpoint =
                response.endpoints().get(0);

        assertEquals(
                "GET",
                endpoint.method()
        );

        assertEquals(
                "/users",
                endpoint.path()
        );

        assertEquals(
                "Get users",
                endpoint.summary()
        );

        assertEquals(
                "Returns all users",
                endpoint.description()
        );

        assertEquals(
                1,
                endpoint.tags().size()
        );

        assertEquals(
                "Users",
                endpoint.tags().get(0)
        );
    }

    @Test
    void shouldParseParameters() {

        String spec = """
                openapi: 3.0.3

                info:
                  title: Parameter API
                  version: 1.0.0

                paths:
                  /users/{id}:
                    get:
                      summary: Get user

                      parameters:
                        - name: id
                          in: path
                          required: true
                          description: User ID
                          schema:
                            type: integer

                        - name: includeDetails
                          in: query
                          required: false
                          description: Include user details
                          schema:
                            type: boolean

                      responses:
                        '200':
                          description: Success
                """;

        ParseSpecResponse response =
                parserService.parse(spec);

        assertEquals(
                1,
                response.endpoints().size()
        );

        EndpointDto endpoint =
                response.endpoints().get(0);

        assertNotNull(endpoint.parameters());

        assertEquals(
                2,
                endpoint.parameters().size()
        );

        assertEquals(
                "id",
                endpoint.parameters().get(0).name()
        );

        assertEquals(
                "path",
                endpoint.parameters().get(0).in()
        );

        assertEquals(
                "integer",
                endpoint.parameters().get(0).type()
        );

        assertTrue(
                endpoint.parameters().get(0).required()
        );

        assertEquals(
                "includeDetails",
                endpoint.parameters().get(1).name()
        );

        assertEquals(
                "query",
                endpoint.parameters().get(1).in()
        );

        assertEquals(
                "boolean",
                endpoint.parameters().get(1).type()
        );

        assertFalse(
                endpoint.parameters().get(1).required()
        );
    }

    @Test
    void shouldParseRequestBodyAndResponses() {

        String spec = """
                openapi: 3.0.3

                info:
                  title: Request Response API
                  version: 1.0.0

                paths:
                  /users:
                    post:
                      summary: Create user

                      requestBody:
                        required: true
                        description: User to create
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/User'

                      responses:
                        '201':
                          description: User created
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'

                        '400':
                          description: Invalid request

                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        ParseSpecResponse response =
                parserService.parse(spec);

        EndpointDto endpoint =
                response.endpoints().get(0);

        /*
         * Request body
         */

        assertNotNull(endpoint.requestBody());

        assertTrue(
                endpoint.requestBody().required()
        );

        assertEquals(
                "User to create",
                endpoint.requestBody().description()
        );

        assertEquals(
                1,
                endpoint.requestBody()
                        .content()
                        .size()
        );

        assertEquals(
                "application/json",
                endpoint.requestBody()
                        .content()
                        .get(0)
                        .contentType()
        );

        assertEquals(
                "#/components/schemas/User",
                endpoint.requestBody()
                        .content()
                        .get(0)
                        .schemaRef()
        );

        /*
         * Responses
         */

        assertNotNull(endpoint.responses());

        assertEquals(
                2,
                endpoint.responses().size()
        );

        assertEquals(
                "201",
                endpoint.responses().get(0).statusCode()
        );

        assertEquals(
                "User created",
                endpoint.responses().get(0).description()
        );

        assertEquals(
                "application/json",
                endpoint.responses()
                        .get(0)
                        .content()
                        .get(0)
                        .contentType()
        );

        assertEquals(
                "#/components/schemas/User",
                endpoint.responses()
                        .get(0)
                        .content()
                        .get(0)
                        .schemaRef()
        );

        assertEquals(
                "400",
                endpoint.responses().get(1).statusCode()
        );
    }

    @Test
    void shouldRejectBlankSpecification() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> parserService.parse("   ")
                );

        assertEquals(
                "OpenAPI specification must not be blank",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectNullSpecification() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> parserService.parse(null)
                );

        assertEquals(
                "OpenAPI specification must not be blank",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectInvalidOpenApiSpecification() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> parserService.parse(
                                "this is not an OpenAPI specification"
                        )
                );

        assertTrue(
                exception.getMessage()
                        .startsWith(
                                "Invalid OpenAPI specification:"
                        )
        );
    }
    @Test
    void shouldParseComponentSchemaProperties() {

        String spec = """
            openapi: 3.0.3

            info:
              title: Schema API
              version: 1.0.0

            paths: {}

            components:
              schemas:
                User:
                  type: object
                  description: User model
                  required:
                    - id
                    - role

                  properties:
                    id:
                      type: integer
                      format: int64
                      description: User ID

                    name:
                      type: string
                      description: User name

                    role:
                      type: string
                      enum:
                        - ADMIN
                        - USER
            """;

        ParseSpecResponse response =
                parserService.parse(spec);

        assertEquals(1, response.schemas().size());

        var user = response.schemas().get(0);

        assertEquals("User", user.name());
        assertEquals("object", user.type());
        assertEquals("User model", user.description());

        assertEquals(3, user.properties().size());

        var id = user.properties().get(0);

        assertEquals("id", id.name());
        assertEquals("integer", id.type());
        assertEquals("int64", id.format());
        assertTrue(id.required());

        var name = user.properties().get(1);

        assertEquals("name", name.name());
        assertEquals("string", name.type());
        assertFalse(name.required());

        var role = user.properties().get(2);

        assertEquals("role", role.name());
        assertTrue(role.required());

        assertEquals(
                List.of("ADMIN", "USER"),
                role.enumValues()
        );
    }
    @Test
    void shouldParseNestedObjectsAndArrays() {

        String spec = """
            openapi: 3.0.3

            info:
              title: Nested Schema API
              version: 1.0.0

            paths: {}

            components:
              schemas:
                User:
                  type: object
                  properties:

                    address:
                      type: object
                      properties:
                        city:
                          type: string
                        zipCode:
                          type: string

                    tags:
                      type: array
                      items:
                        type: string
            """;

        ParseSpecResponse response =
                parserService.parse(spec);

        var user = response.schemas().get(0);

        var address = user.properties().get(0);

        assertEquals("address", address.name());
        assertEquals("object", address.type());

        assertEquals(
                2,
                address.properties().size()
        );

        assertEquals(
                "city",
                address.properties().get(0).name()
        );

        assertEquals(
                "zipCode",
                address.properties().get(1).name()
        );

        var tags = user.properties().get(1);

        assertEquals("tags", tags.name());
        assertEquals("array", tags.type());
        assertEquals("string", tags.itemType());
        assertNull(tags.itemSchemaRef());
    }
    @Test
    void shouldResolveReferencesAndPreventCircularRecursion() {

        String spec = """
            openapi: 3.0.3

            info:
              title: Reference API
              version: 1.0.0

            paths: {}

            components:
              schemas:

                User:
                  type: object
                  properties:

                    address:
                      $ref: '#/components/schemas/Address'

                    orders:
                      type: array
                      items:
                        $ref: '#/components/schemas/Order'

                    manager:
                      $ref: '#/components/schemas/User'

                Address:
                  type: object
                  properties:
                    city:
                      type: string

                Order:
                  type: object
                  properties:
                    id:
                      type: integer
            """;

        ParseSpecResponse response =
                parserService.parse(spec);

        var user = response.schemas()
                .stream()
                .filter(schema -> schema.name().equals("User"))
                .findFirst()
                .orElseThrow();

        var address = user.properties().get(0);

        assertEquals(
                "#/components/schemas/Address",
                address.schemaRef()
        );

        assertEquals("object", address.type());

        assertEquals(
                1,
                address.properties().size()
        );

        assertEquals(
                "city",
                address.properties().get(0).name()
        );

        var orders = user.properties().get(1);

        assertEquals("array", orders.type());

        assertEquals(
                "#/components/schemas/Order",
                orders.itemSchemaRef()
        );

        assertEquals(
                1,
                orders.properties().size()
        );

        assertEquals(
                "id",
                orders.properties().get(0).name()
        );

        /*
         * User -> manager -> User
         *
         * The reference should remain, but recursion must stop.
         */

        var manager = user.properties().get(2);

        assertEquals(
                "#/components/schemas/User",
                manager.schemaRef()
        );

        assertTrue(manager.properties().isEmpty());
    }
    @Test
    void shouldParseSchemaComposition() {

        String spec = """
            openapi: 3.0.3

            info:
              title: Composition API
              version: 1.0.0

            paths: {}

            components:
              schemas:

                User:
                  type: object
                  properties:
                    id:
                      type: integer
                    name:
                      type: string

                Employee:
                  allOf:
                    - $ref: '#/components/schemas/User'
                    - type: object
                      properties:
                        employeeId:
                          type: string

                Cat:
                  type: object
                  properties:
                    meowVolume:
                      type: integer

                Dog:
                  type: object
                  properties:
                    barkVolume:
                      type: integer

                Pet:
                  oneOf:
                    - $ref: '#/components/schemas/Cat'
                    - $ref: '#/components/schemas/Dog'

                EmailContact:
                  type: object

                PhoneContact:
                  type: object

                Contact:
                  anyOf:
                    - $ref: '#/components/schemas/EmailContact'
                    - $ref: '#/components/schemas/PhoneContact'
            """;

        ParseSpecResponse response =
                parserService.parse(spec);

        var employee = response.schemas()
                .stream()
                .filter(schema -> schema.name().equals("Employee"))
                .findFirst()
                .orElseThrow();

        assertEquals("object", employee.type());

        /*
         * allOf gets flattened.
         *
         * User gives us id + name.
         * Employee adds employeeId.
         */

        assertEquals(
                3,
                employee.properties().size()
        );

        assertEquals(
                List.of("#/components/schemas/User"),
                employee.composition().allOf()
        );

        var pet = response.schemas()
                .stream()
                .filter(schema -> schema.name().equals("Pet"))
                .findFirst()
                .orElseThrow();

        assertTrue(pet.properties().isEmpty());

        assertEquals(
                List.of(
                        "#/components/schemas/Cat",
                        "#/components/schemas/Dog"
                ),
                pet.composition().oneOf()
        );

        var contact = response.schemas()
                .stream()
                .filter(schema -> schema.name().equals("Contact"))
                .findFirst()
                .orElseThrow();

        assertTrue(contact.properties().isEmpty());

        assertEquals(
                List.of(
                        "#/components/schemas/EmailContact",
                        "#/components/schemas/PhoneContact"
                ),
                contact.composition().anyOf()
        );
    }
}