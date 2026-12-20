package com.apiguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EndpointImpactSummaryIntegrationTest {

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
    // Test 1 — schema change in request body only → requestImpacts populated, responseImpacts empty
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_inRequestBodyOnly_populatesRequestImpacts() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /items:
                    post:
                      summary: Create item
                      description: Creates an item
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/Item'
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
                      description: Creates an item
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/Item'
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
                jsonPath("$.endpointImpacts[?(@.path == '/items' && @.method == 'POST')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/items' && @.method == 'POST')].requestImpacts[*]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/items' && @.method == 'POST')].responseImpacts[*]").isEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 2 — schema change in response body only → responseImpacts populated, requestImpacts empty
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_inResponseBodyOnly_populatesResponseImpacts() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /items/{id}:
                    get:
                      summary: Get item
                      description: Returns an item
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Item'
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
                      description: Returns an item
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Item'
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        name:
                          type: string
                        status:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/items/{id}' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/items/{id}' && @.method == 'GET')].responseImpacts[*]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/items/{id}' && @.method == 'GET')].requestImpacts[*]").isEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 3 — same endpoint impacted in both request and response
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_affectsBothRequestAndResponse_bothListsPopulated() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users/{id}:
                    put:
                      summary: Update user
                      description: Updates a user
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
                      description: Updates a user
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
                        email:
                          type: string
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/users/{id}' && @.method == 'PUT')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/users/{id}' && @.method == 'PUT')].requestImpacts[*]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/users/{id}' && @.method == 'PUT')].responseImpacts[*]").isNotEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 4 — breaking change (PARAMETER_REMOVED) attached to endpoint → riskLevel HIGH
    // -----------------------------------------------------------------------
    @Test
    void breakingChange_onEndpoint_populatesBreakingChangesAndHighRisk() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns orders
                      parameters:
                        - name: status
                          in: query
                          required: false
                          description: Filter by status
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                """;

        // Remove the status parameter entirely → PARAMETER_REMOVED (always breaking)
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns orders
                      responses:
                        '200':
                          description: OK
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'GET')].breakingChanges[*]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'GET' && @.riskLevel == 'HIGH')]").isNotEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 5 — governance issue attached to endpoint → governanceIssues populated
    // -----------------------------------------------------------------------
    @Test
    void governanceIssue_onEndpoint_populatesGovernanceIssues() throws Exception {
        // Operation deliberately missing summary and description to trigger governance issues
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /products:
                    get:
                      responses:
                        '200':
                          description: OK
                components:
                  schemas:
                    Product:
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
                  /products:
                    get:
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        name:
                          type: string
                        price:
                          type: number
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/products' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/products' && @.method == 'GET')].governanceIssues[*]").isNotEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 6 — multiple schema impacts on same endpoint → single EndpointImpactDto with all impacts
    // -----------------------------------------------------------------------
    @Test
    void multipleSchemaChanges_onSameEndpoint_groupedIntoOneEntry() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      description: Creates a user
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
                      required:
                        - name
                      properties:
                        name:
                          type: string
                        age:
                          type: integer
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
                      description: Creates a user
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
                      required:
                        - name
                      properties:
                        name:
                          type: string
                        age:
                          type: string
                        email:
                          type: string
                """;

        // age type changed (FIELD_TYPE_CHANGED) + email added (FIELD_ADDED) → 2 requestImpacts in 1 entry
        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/users' && @.method == 'POST')]").value(hasSize(1)),
                jsonPath("$.endpointImpacts[?(@.path == '/users' && @.method == 'POST')].requestImpacts[*]").value(hasSize(2)));
    }

    // -----------------------------------------------------------------------
    // Test 7 — same schema change impacts multiple endpoints → separate EndpointImpactDto per operation
    // -----------------------------------------------------------------------
    @Test
    void schemaChange_impactsMultipleEndpoints_separateEntryPerEndpoint() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: List users
                      description: Returns users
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
                      description: Returns a user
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
                      description: Returns users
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
                      description: Returns a user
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
                jsonPath("$.endpointImpacts[?(@.path == '/users' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/users/{id}' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts").value(hasSize(2)));
    }

    // -----------------------------------------------------------------------
    // Test 8 — FIELD_TYPE_CHANGED elevates endpoint risk to HIGH even without a breaking change
    // -----------------------------------------------------------------------
    @Test
    void fieldTypeChanged_elevatesEndpointRiskToHigh_withoutBreakingChange() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /products/{id}:
                    get:
                      summary: Get product
                      description: Returns a product
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        price:
                          type: string
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /products/{id}:
                    get:
                      summary: Get product
                      description: Returns a product
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        price:
                          type: number
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/products/{id}' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/products/{id}' && @.method == 'GET' && @.riskLevel == 'HIGH')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/products/{id}' && @.method == 'GET')].breakingChanges[*]").isEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 9 — FIELD_ADDED only → endpoint risk remains LOW
    // -----------------------------------------------------------------------
    @Test
    void fieldAddedOnly_endpointRiskIsLow() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /products/{id}:
                    get:
                      summary: Get product
                      description: Returns a product
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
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
                  /products/{id}:
                    get:
                      summary: Get product
                      description: Returns a product
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        name:
                          type: string
                        rating:
                          type: number
                """;

        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/products/{id}' && @.method == 'GET')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/products/{id}' && @.method == 'GET' && @.riskLevel == 'LOW')]").isNotEmpty());
    }

    // -----------------------------------------------------------------------
    // Test 10 — deduplication: schema referenced in multiple response codes, impact appears once
    // -----------------------------------------------------------------------
    @Test
    void schemaReferenced_inMultipleResponseCodes_deduplicatedInEndpointSummary() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    post:
                      summary: Create order
                      description: Creates an order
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
                      description: Creates an order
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

        // Order.total FIELD_ADDED: one requestImpact entry and one responseImpact entry (not three)
        perform(oldSpec, newSpec,
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'POST')]").isNotEmpty(),
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'POST')].requestImpacts[*]").value(hasSize(1)),
                jsonPath("$.endpointImpacts[?(@.path == '/orders' && @.method == 'POST')].responseImpacts[*]").value(hasSize(1)));
    }
}
