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
class AnalyzeChangeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String URL = "/api/v1/analyze-change";

    @Test
    void endpointRemoved_producesBreakingChange() throws Exception {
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
                  /legacy:
                    get:
                      summary: Legacy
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

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[?(@.type == 'ENDPOINT_REMOVED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'ENDPOINT_REMOVED')]").exists())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(1))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists());
    }

    @Test
    void methodRemoved_producesBreakingChange() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /products:
                    get:
                      summary: Get products
                      responses:
                        '200':
                          description: OK
                    post:
                      summary: Create product
                      responses:
                        '201':
                          description: Created
                """;

        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /products:
                    get:
                      summary: Get products
                      responses:
                        '200':
                          description: OK
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[?(@.type == 'METHOD_REMOVED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'METHOD_REMOVED')]").exists())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(1))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists());
    }

    @Test
    void parameterRemoved_producesBreakingChange() throws Exception {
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
                .andExpect(jsonPath("$.changes[?(@.type == 'PARAMETER_REMOVED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'PARAMETER_REMOVED')]").exists())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(2))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_PARAMETER_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_PARAMETER_DESCRIPTION')]").exists());
    }

    @Test
    void parameterOptionalToRequired_producesBreakingChange() throws Exception {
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
                          required: true
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[?(@.type == 'PARAMETER_REQUIRED_CHANGED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'PARAMETER_REQUIRED_CHANGED')]").exists())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(2))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_PARAMETER_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_PARAMETER_DESCRIPTION')]").exists());
    }

    @Test
    void parameterRequiredToOptional_noBreakingChange() throws Exception {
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
                          required: true
                          schema:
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
                .andExpect(jsonPath("$.changes[?(@.type == 'PARAMETER_REQUIRED_CHANGED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'PARAMETER_REQUIRED_CHANGED')]").doesNotExist())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("LOW"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(false))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(2))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_PARAMETER_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").doesNotExist())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_PARAMETER_DESCRIPTION')]").exists());
    }

    @Test
    void parameterTypeChanged_producesHighSeverityBreakingChange() throws Exception {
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
                  /users:
                    get:
                      summary: Get users
                      parameters:
                        - name: page
                          in: query
                          required: false
                          schema:
                            type: string
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[?(@.type == 'PARAMETER_TYPE_CHANGED')]").exists())
                .andExpect(jsonPath("$.breakingChanges[?(@.type == 'PARAMETER_TYPE_CHANGED')]").exists())
                .andExpect(jsonPath("$.riskSummary.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.riskSummary.hasBreakingChanges").value(true))
                .andExpect(jsonPath("$.riskSummary.governanceIssueCount").value(2))
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_PARAMETER_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_PARAMETER_DESCRIPTION')]").exists());
    }

    @Test
    void governance_allThreeRulesDetected() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /orders:
                    get:
                      summary: Get orders
                      responses:
                        '200':
                          description: OK
                """;

        // No summary, no description on operation; no description on parameter
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /orders:
                    post:
                      parameters:
                        - name: customerId
                          in: query
                          required: true
                          schema:
                            type: string
                      responses:
                        '201':
                          description: Created
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_SUMMARY')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.governanceIssues[?(@.ruleId == 'MISSING_PARAMETER_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'CONSIDER_VERSION_BUMP')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_SUMMARY')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_OPERATION_DESCRIPTION')]").exists())
                .andExpect(jsonPath("$.suggestions[?(@.suggestionType == 'ADD_PARAMETER_DESCRIPTION')]").exists());
    }

    @Test
    void governance_fullyDocumented_noIssues() throws Exception {
        String oldSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      description: Returns a list of users
                      responses:
                        '200':
                          description: OK
                """;

        // summary, description, and parameter description all present
        String newSpec = """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 2.0.0
                paths:
                  /users:
                    get:
                      summary: Get users
                      description: Returns a list of users
                      parameters:
                        - name: filter
                          in: query
                          required: false
                          description: Filter users by name
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(oldSpec, newSpec)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.governanceIssues").isEmpty())
                .andExpect(jsonPath("$.suggestions").isEmpty());
    }

    @Test
    void emptySpec_returns400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldSpec\": \"\", \"newSpec\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    private String body(String oldSpec, String newSpec) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "oldSpec", oldSpec,
                "newSpec", newSpec
        ));
    }
}
