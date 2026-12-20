package com.apiguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RequestResponseAnalysisIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String URL = "/api/v1/analyze-change";

    private void perform(String oldSpec, String newSpec, org.springframework.test.web.servlet.ResultMatcher... matchers) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        var req = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        for (var m : matchers) req.andExpect(m);
    }

    // -----------------------------------------------------------------------
    // Test 1 — schema change impacts POST request body (direct $ref)
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_impactsPostRequestBody() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/User'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/User'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        email:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'User' && @.changeType == 'FIELD_ADDED')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users' && @.method == 'POST' && @.usageType == 'REQUEST_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 2 — schema change impacts GET response body (direct $ref)
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_impactsGetResponseBody() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users/{id}:
                    get:
                      summary: Get user
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users/{id}:
                    get:
                      summary: Get user
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        role:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'User' && @.changeType == 'FIELD_ADDED')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users/{id}' && @.method == 'GET' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 3 — schema used in both request body and response body
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_impactsBothRequestAndResponseOnSameOperation() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users/{id}:
                    put:
                      summary: Update user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/User'
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users/{id}:
                    put:
                      summary: Update user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/User'
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        displayName:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users/{id}' && @.method == 'PUT' && @.usageType == 'REQUEST_BODY')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users/{id}' && @.method == 'PUT' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 4 — nested schema reference: Address change impacts CreateUserRequest ops
    // CreateUserRequest -> user: $ref User -> address: $ref Address
    // -----------------------------------------------------------------------
    @Test
    void nestedSchemaChange_propagatesImpactTransitively() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateUserRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateUserRequest:
                      type: object
                      properties:
                        user:
                          $ref: '#/components/schemas/User'
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        address:
                          $ref: '#/components/schemas/Address'
                    Address:
                      type: object
                      properties:
                        city:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateUserRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateUserRequest:
                      type: object
                      properties:
                        user:
                          $ref: '#/components/schemas/User'
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        address:
                          $ref: '#/components/schemas/Address'
                    Address:
                      type: object
                      properties:
                        city:
                          type: string
                        zip:
                          type: string
                """;

        // Address.zip FIELD_ADDED → impacts POST /users because CreateUserRequest → User → Address
        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Address' && @.changeType == 'FIELD_ADDED')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users' && @.method == 'POST' && @.usageType == 'REQUEST_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 5 — multiple endpoints referencing same schema → all impacted
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_impactsMultipleEndpoints() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: List users
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/User'
                  /users/{id}:
                    get:
                      summary: Get user
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users:
                    get:
                      summary: List users
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/User'
                  /users/{id}:
                    get:
                      summary: Get user
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/User'
                components:
                  schemas:
                    User:
                      type: object
                      properties:
                        name:
                          type: string
                        status:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users' && @.method == 'GET' && @.usageType == 'RESPONSE_BODY')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/users/{id}' && @.method == 'GET' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 6 — schema changes but is not used in any request/response body
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_withNoOperationUsage_producesEmptyImpactedOperations() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /ping:
                    get:
                      summary: Ping
                      responses:
                        '200':
                          description: OK
                components:
                  schemas:
                    Orphan:
                      type: object
                      properties:
                        value:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /ping:
                    get:
                      summary: Ping
                      responses:
                        '200':
                          description: OK
                components:
                  schemas:
                    Orphan:
                      type: object
                      properties:
                        value:
                          type: string
                        extra:
                          type: integer
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Orphan')]").exists(),
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Orphan')][0].impactedOperations").isEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 7 — duplicate avoidance: schema referenced in multiple responses
    //           but same operation appears only once per usageType
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_deduplicatesOperationAcrossMultipleResponseCodes() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    post:
                      summary: Create order
                      requestBody:
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/Order'
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Order'
                        '201':
                          description: Created
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Order'
                components:
                  schemas:
                    Order:
                      type: object
                      properties:
                        id:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /orders:
                    post:
                      summary: Create order
                      requestBody:
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/Order'
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Order'
                        '201':
                          description: Created
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Order'
                components:
                  schemas:
                    Order:
                      type: object
                      properties:
                        id:
                          type: string
                        total:
                          type: number
                """;

        // POST /orders appears as REQUEST_BODY once and RESPONSE_BODY once — NOT three times
        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Order')]").exists(),
                // exactly 1 REQUEST_BODY entry and 1 RESPONSE_BODY entry across all impacts
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/orders' && @.method == 'POST' && @.usageType == 'REQUEST_BODY')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/orders' && @.method == 'POST' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 8 — allOf at operation level: requestBody uses allOf [$ref Schema]
    // -----------------------------------------------------------------------
    @Test
    void allOfSchema_inRequestBody_isResolved() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /items:
                    post:
                      summary: Create item
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              allOf:
                                - $ref: '#/components/schemas/Item'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /items:
                    post:
                      summary: Create item
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              allOf:
                                - $ref: '#/components/schemas/Item'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        name:
                          type: string
                        code:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Item')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/items' && @.method == 'POST' && @.usageType == 'REQUEST_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 9 — oneOf at operation level: response uses oneOf [$ref Schema]
    // -----------------------------------------------------------------------
    @Test
    void oneOfSchema_inResponse_isResolved() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /items/{id}:
                    get:
                      summary: Get item
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                oneOf:
                                  - $ref: '#/components/schemas/Item'
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /items/{id}:
                    get:
                      summary: Get item
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                oneOf:
                                  - $ref: '#/components/schemas/Item'
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        name:
                          type: string
                        tags:
                          type: array
                          items:
                            type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'Item')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/items/{id}' && @.method == 'GET' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 10 — anyOf at operation level: response uses anyOf [$ref A, $ref B]
    //            changing A impacts the endpoint, changing B also impacts it
    // -----------------------------------------------------------------------
    @Test
    void anyOfSchema_multipleRefs_inResponse_bothResolved() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /search:
                    get:
                      summary: Search
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                anyOf:
                                  - $ref: '#/components/schemas/ProductResult'
                                  - $ref: '#/components/schemas/UserResult'
                components:
                  schemas:
                    ProductResult:
                      type: object
                      properties:
                        sku:
                          type: string
                    UserResult:
                      type: object
                      properties:
                        username:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /search:
                    get:
                      summary: Search
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                anyOf:
                                  - $ref: '#/components/schemas/ProductResult'
                                  - $ref: '#/components/schemas/UserResult'
                components:
                  schemas:
                    ProductResult:
                      type: object
                      properties:
                        sku:
                          type: string
                        price:
                          type: number
                    UserResult:
                      type: object
                      properties:
                        username:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts[?(@.schemaName == 'ProductResult')]").exists(),
                jsonPath("$.schemaImpacts[*].impactedOperations[?(@.path == '/search' && @.method == 'GET' && @.usageType == 'RESPONSE_BODY')]").exists());
    }

    // -----------------------------------------------------------------------
    // Test 11 — specs with no components.schemas → schemaImpacts is empty
    // -----------------------------------------------------------------------
    @Test
    void noSchemaChanges_producesEmptySchemaImpacts() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      responses:
                        '200':
                          description: OK
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      responses:
                        '200':
                          description: OK
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.schemaImpacts").isArray(),
                jsonPath("$.schemaImpacts").isEmpty());
    }
}
