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
class SuggestionServiceV2IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String URL = "/api/v1/analyze-change";

    // ── Test 1 ─────────────────────────────────────────────────────────────
    // Breaking change (PARAMETER_REMOVED) → CONSIDER_VERSION_BUMP + REVIEW_RELEASE_RISK + VALIDATE_IMPACTED_CONSUMERS
    @Test
    void breakingChange_triggersConsiderVersionBumpAndReviewReleaseRisk() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns all orders
                      parameters:
                        - name: page
                          in: query
                          required: false
                          description: Page number
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: OK
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 2.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns all orders
                      responses:
                        '200':
                          description: OK
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP' && @.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'VALIDATE_IMPACTED_CONSUMERS' && @.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RELEASE_RISK' && @.scope == 'API')]").isNotEmpty());
    }

    // ── Test 2 ─────────────────────────────────────────────────────────────
    @Test
    void responseTypeChange_requiresVersionAndReleaseReview() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Items API
                  version: 1.0.0
                paths:
                  /items:
                    get:
                      summary: List items
                      description: Returns all items
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Item'
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        id:
                          type: string
                        price:
                          type: number
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Items API
                  version: 2.0.0
                paths:
                  /items:
                    get:
                      summary: List items
                      description: Returns all items
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Item'
                components:
                  schemas:
                    Item:
                      type: object
                      properties:
                        id:
                          type: string
                        price:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").isNotEmpty())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RELEASE_RISK')]").isNotEmpty())
                .andExpect(jsonPath("$.breakingChanges[0].type").value("FIELD_TYPE_CHANGED"));
    }

    // ── Test 3 ─────────────────────────────────────────────────────────────
    // Governance issues (missing description + summary) → COMPLETE_API_DOCUMENTATION (API-level)
    @Test
    void documentationGovernanceIssues_triggerCompleteApiDocumentation() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Products API
                  version: 1.0.0
                paths:
                  /products:
                    post:
                      summary: Create product
                      description: Creates a new product
                      responses:
                        '201':
                          description: Created
                """;

        // newSpec removes description and summary from POST /products
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Products API
                  version: 1.0.0
                paths:
                  /products:
                    post:
                      responses:
                        '201':
                          description: Created
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'COMPLETE_API_DOCUMENTATION' && @.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION' && @.path == '/products')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_SUMMARY' && @.path == '/products')]").isNotEmpty());
    }

    // ── Test 4 ─────────────────────────────────────────────────────────────
    // FIELD_TYPE_CHANGED in requestBody → REVIEW_REQUEST_COMPATIBILITY (ENDPOINT scope)
    @Test
    void fieldTypeChangedInRequest_triggersReviewRequestCompatibility() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 1.0.0
                paths:
                  /orders:
                    post:
                      summary: Create order
                      description: Creates a new order
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateOrderRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateOrderRequest:
                      type: object
                      properties:
                        quantity:
                          type: integer
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 2.0.0
                paths:
                  /orders:
                    post:
                      summary: Create order
                      description: Creates a new order
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateOrderRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateOrderRequest:
                      type: object
                      properties:
                        quantity:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_REQUEST_COMPATIBILITY' && @.scope == 'ENDPOINT' && @.path == '/orders' && @.method == 'POST')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RESPONSE_COMPATIBILITY')]").doesNotExist());
    }

    // ── Test 5 ─────────────────────────────────────────────────────────────
    // FIELD_TYPE_CHANGED in response → REVIEW_RESPONSE_COMPATIBILITY (ENDPOINT scope)
    @Test
    void fieldTypeChangedInResponse_triggersReviewResponseCompatibility() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Products API
                  version: 1.0.0
                paths:
                  /products:
                    get:
                      summary: List products
                      description: Returns all products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: string
                        price:
                          type: number
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Products API
                  version: 2.0.0
                paths:
                  /products:
                    get:
                      summary: List products
                      description: Returns all products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Product'
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: string
                        price:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RESPONSE_COMPATIBILITY' && @.scope == 'ENDPOINT' && @.path == '/products' && @.method == 'GET')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_REQUEST_COMPATIBILITY')]").doesNotExist());
    }

    // ── Test 6 ─────────────────────────────────────────────────────────────
    // MISSING_OPERATION_DESCRIPTION governance rule → ADD_OPERATION_DESCRIPTION (ENDPOINT scope)
    @Test
    void missingOperationDescription_triggersAddOperationDescription() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      description: Returns all users
                      responses:
                        '200':
                          description: OK
                """;

        // newSpec drops the description from GET /users
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      responses:
                        '200':
                          description: OK
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION' && @.scope == 'ENDPOINT' && @.path == '/users' && @.method == 'GET')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_SUMMARY')]").doesNotExist());
    }

    // ── Test 7 ─────────────────────────────────────────────────────────────
    // MISSING_OPERATION_SUMMARY governance rule → ADD_OPERATION_SUMMARY (ENDPOINT scope)
    @Test
    void missingOperationSummary_triggersAddOperationSummary() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      description: Returns all users
                      responses:
                        '200':
                          description: OK
                """;

        // newSpec drops the summary from GET /users
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      description: Returns all users
                      responses:
                        '200':
                          description: OK
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_SUMMARY' && @.scope == 'ENDPOINT' && @.path == '/users' && @.method == 'GET')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").doesNotExist());
    }

    // ── Test 8 ─────────────────────────────────────────────────────────────
    // Multiple compat-risk schema changes on the same endpoint produce exactly ONE
    // REVIEW_REQUEST_COMPATIBILITY suggestion (deduplication by type + path + method).
    @Test
    void multipleCompatRisksOnSameEndpoint_producesExactlyOneReviewRequestCompatibility() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 1.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      description: Creates a new user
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
                        name:
                          type: string
                        age:
                          type: integer
                """;

        // Two compat-risk changes: name optional→required (FIELD_REQUIRED_CHANGED) + age integer→string (FIELD_TYPE_CHANGED)
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Users API
                  version: 2.0.0
                paths:
                  /users:
                    post:
                      summary: Create user
                      description: Creates a new user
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
                      required:
                        - name
                      properties:
                        name:
                          type: string
                        age:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                // exactly one REVIEW_REQUEST_COMPATIBILITY for POST /users — not two
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_REQUEST_COMPATIBILITY')]").value(hasSize(1)))
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_REQUEST_COMPATIBILITY' && @.path == '/users' && @.method == 'POST')]").isNotEmpty());
    }

    // ── Test 9 ─────────────────────────────────────────────────────────────
    // Breaking change + schema FIELD_TYPE_CHANGED + governance issue in one request:
    // API-level and endpoint-level suggestions coexist in the same response.
    @Test
    void breakingAndSchemaAndGovernance_apiLevelAndEndpointLevelSuggestionsCoexist() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns all orders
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
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Order'
                    post:
                      summary: Create order
                      description: Creates an order
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateOrderRequest'
                      responses:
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
                        amount:
                          type: number
                    CreateOrderRequest:
                      type: object
                      properties:
                        customerId:
                          type: string
                """;

        // Changes: remove 'status' param (PARAMETER_REMOVED), Order.amount number→string (FIELD_TYPE_CHANGED),
        // POST /orders loses description (governance: MISSING_OPERATION_DESCRIPTION)
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Orders API
                  version: 2.0.0
                paths:
                  /orders:
                    get:
                      summary: List orders
                      description: Returns all orders
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                type: array
                                items:
                                  $ref: '#/components/schemas/Order'
                    post:
                      summary: Create order
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateOrderRequest'
                      responses:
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
                        amount:
                          type: string
                    CreateOrderRequest:
                      type: object
                      properties:
                        customerId:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                // API-level suggestions present
                .andExpect(jsonPath("$.suggestions[?(@.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP' && @.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RELEASE_RISK' && @.scope == 'API')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'COMPLETE_API_DOCUMENTATION' && @.scope == 'API')]").isNotEmpty())
                // Endpoint-level suggestions present
                .andExpect(jsonPath("$.suggestions[?(@.scope == 'ENDPOINT')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RESPONSE_COMPATIBILITY' && @.scope == 'ENDPOINT')]").isNotEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION' && @.path == '/orders' && @.method == 'POST')]").isNotEmpty());
    }

    // ── Test 10 ─────────────────────────────────────────────────────────────
    // Fully documented spec with only a FIELD_ADDED (LOW risk, no breaking changes,
    // no governance issues) → suggestions list is empty.
    @Test
    void cleanLowRiskChange_producesNoSuggestions() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Items API
                  version: 1.0.0
                paths:
                  /items:
                    post:
                      summary: Create item
                      description: Creates a new item in the catalog
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateItemRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateItemRequest:
                      type: object
                      properties:
                        name:
                          type: string
                """;

        // Only FIELD_ADDED (description field) — non-breaking, LOW risk
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Items API
                  version: 2.0.0
                paths:
                  /items:
                    post:
                      summary: Create item
                      description: Creates a new item in the catalog
                      requestBody:
                        required: true
                        content:
                          application/json:
                            schema:
                              $ref: '#/components/schemas/CreateItemRequest'
                      responses:
                        '201':
                          description: Created
                components:
                  schemas:
                    CreateItemRequest:
                      type: object
                      properties:
                        name:
                          type: string
                        notes:
                          type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("LOW"))
                .andExpect(jsonPath("$.breakingChanges").isEmpty())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").doesNotExist())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_RELEASE_RISK')]").doesNotExist())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'VALIDATE_IMPACTED_CONSUMERS')]").doesNotExist())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'REVIEW_REQUEST_COMPATIBILITY')]").doesNotExist());
    }

    private String body(String oldSpec, String newSpec) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "oldSpec", oldSpec,
                "newSpec", newSpec
        ));
    }
}
