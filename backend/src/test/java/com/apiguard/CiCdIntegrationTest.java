package com.apiguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CiCdIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String URL = "/api/v1/ci-analyze";

    // Test 1: no breaking changes, LOW risk, no HIGH-risk endpoints → PASS
    @Test
    void passDecision_noBreakingChanges_lowRisk_noHighRiskEndpoints() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /items:
                    get:
                      summary: Get items
                      description: Returns a list of items
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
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
                    get:
                      summary: Get items
                      description: Returns a list of items
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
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
                .andExpect(jsonPath("$.pipelineDecision.status").value("PASS"))
                .andExpect(jsonPath("$.pipelineDecision.reasons").isEmpty())
                .andExpect(jsonPath("$.analysisSummary.breakingChangeCount").value(0))
                .andExpect(jsonPath("$.analysisSummary.hasBreakingChanges").value(false))
                .andExpect(jsonPath("$.analysisSummary.overallRiskLevel").value("LOW"));
    }

    // Test 2: PARAMETER_REMOVED → FAIL due to breaking changes
    @Test
    void failDecision_breakingChangesDetected() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: Get orders
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                        - name: page
                          in: query
                          required: false
                          schema:
                            type: integer
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /orders:
                    get:
                      summary: Get orders
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pipelineDecision.status").value("FAIL"))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Breaking changes detected")))
                .andExpect(jsonPath("$.analysisSummary.breakingChangeCount").value(1))
                .andExpect(jsonPath("$.analysisSummary.hasBreakingChanges").value(true));
    }

    // Test 3: breaking change → riskLevel=HIGH → FAIL due to overall HIGH risk
    @Test
    void failDecision_overallHighRiskLevel() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: Get orders
                      parameters:
                        - name: page
                          in: query
                          required: false
                          schema:
                            type: integer
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /orders:
                    get:
                      summary: Get orders
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pipelineDecision.status").value("FAIL"))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Overall API risk classified as HIGH")))
                .andExpect(jsonPath("$.analysisSummary.overallRiskLevel").value("HIGH"));
    }

    @Test
    void responseFieldTypeChange_blocksWithAllThreeReasons() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: integer
                        price:
                          type: number
                paths:
                  /products:
                    get:
                      summary: Get products
                      description: Returns a list of products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: integer
                        price:
                          type: string
                paths:
                  /products:
                    get:
                      summary: Get products
                      description: Returns a list of products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pipelineDecision.status").value("FAIL"))
                .andExpect(jsonPath("$.pipelineDecision.reasons")
                        .value(hasItem("One or more endpoints are classified as HIGH risk")))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasSize(3)))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Breaking changes detected")))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Overall API risk classified as HIGH")))
                .andExpect(jsonPath("$.analysisSummary.breakingChangeCount").value(1))
                .andExpect(jsonPath("$.analysisSummary.overallRiskLevel").value("HIGH"))
                .andExpect(jsonPath("$.analysisSummary.highRiskEndpointCount").value(1));
    }

    // Test 5: verify all analysisSummary counts are correct
    @Test
    void analysisSummaryCounts_areCorrect() throws Exception {
        // PARAMETER_REMOVED (1 breaking change), 2 governance issues (no op description, no param description)
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                        - name: page
                          in: query
                          required: false
                          description: Page number
                          schema:
                            type: integer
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
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.analysisSummary.breakingChangeCount").value(1))
                .andExpect(jsonPath("$.analysisSummary.governanceIssueCount").value(2))
                .andExpect(jsonPath("$.analysisSummary.highRiskEndpointCount").value(1))
                .andExpect(jsonPath("$.analysisSummary.endpointImpactCount").value(1))
                .andExpect(jsonPath("$.analysisSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.analysisSummary.overallRiskLevel").value("HIGH"))
                .andExpect(jsonPath("$.analysisSummary.suggestionCount").value(7));
    }

    // Test 6: markdown contains all expected structural sections
    @Test
    void markdownSummary_includesKeyStructure() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                        - name: page
                          in: query
                          required: false
                          description: Page number
                          schema:
                            type: integer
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
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markdownSummary").value(containsString("# APIGuard Analysis Summary")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Pipeline Decision")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Overall Risk")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Breaking Changes")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Governance Issues")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Endpoint Impact")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## Suggested Actions")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("1 breaking change detected")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("2 governance issues detected")));
    }

    // Test 7: markdown contains High-Risk Endpoints section with endpoint entry
    @Test
    void markdownSummary_includesHighRiskEndpoints_whenPresent() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: integer
                        price:
                          type: number
                paths:
                  /products:
                    get:
                      summary: Get products
                      description: Returns a list of products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                components:
                  schemas:
                    Product:
                      type: object
                      properties:
                        id:
                          type: integer
                        price:
                          type: string
                paths:
                  /products:
                    get:
                      summary: Get products
                      description: Returns a list of products
                      responses:
                        '200':
                          description: OK
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Product'
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markdownSummary").value(containsString("## High-Risk Endpoints")))
                .andExpect(jsonPath("$.markdownSummary").value(containsString("GET /products")));
    }

    // Test 8: all 3 fail conditions present → reasons list has exactly 3 distinct entries
    @Test
    void reasons_areDeduplicatedAndContainAllFailReasons() throws Exception {
        // PARAMETER_REMOVED → breakingChange + riskLevel=HIGH + HIGH-risk endpoint
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                        - name: page
                          in: query
                          required: false
                          description: Page number
                          schema:
                            type: integer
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
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pipelineDecision.status").value("FAIL"))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasSize(3)))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Breaking changes detected")))
                .andExpect(jsonPath("$.pipelineDecision.reasons").value(hasItem("Overall API risk classified as HIGH")))
                .andExpect(jsonPath("$.pipelineDecision.reasons")
                        .value(hasItem("One or more endpoints are classified as HIGH risk")));
    }

    private String body(String oldSpec, String newSpec) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "oldSpec", oldSpec,
                "newSpec", newSpec
        ));
    }
}
