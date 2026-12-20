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
class SchemaDiffIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String URL = "/api/v1/analyze-change";

    // --- Base spec helpers ---

    private String specWithSchema(String schemaYaml) {
        return """
                openapi: 3.0.0
                info:
                  title: Test API
                  version: 1.0.0
                paths: {}
                components:
                  schemas:
                """ + schemaYaml.indent(4);
    }

    private String perform(String oldSpec, String newSpec) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        return mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    // --- Tests ---

    @Test
    void fieldAdded_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    name:
                      type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    name:
                      type: string
                    email:
                      type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'FIELD_ADDED' && @.propertyPath == 'User.email')]").exists());
    }

    @Test
    void fieldRemoved_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    name:
                      type: string
                    email:
                      type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    name:
                      type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'FIELD_REMOVED' && @.propertyPath == 'User.email')]").exists());
    }

    @Test
    void fieldTypeChanged_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    age:
                      type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    age:
                      type: integer
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'FIELD_TYPE_CHANGED' && @.propertyPath == 'User.age' && @.oldType == 'string' && @.newType == 'integer')]").exists());
    }

    @Test
    void fieldRequiredChanged_optionalToRequired_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    email:
                      type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  required:
                    - email
                  properties:
                    email:
                      type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'FIELD_REQUIRED_CHANGED' && @.propertyPath == 'User.email')]").exists());
    }

    @Test
    void fieldRequiredChanged_requiredToOptional_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                Account:
                  type: object
                  required:
                    - id
                  properties:
                    id:
                      type: string
                """);

        String newSpec = specWithSchema("""
                Account:
                  type: object
                  properties:
                    id:
                      type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'FIELD_REQUIRED_CHANGED' && @.propertyPath == 'Account.id')]").exists());
    }

    @Test
    void enumValueAdded_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                Order:
                  type: object
                  properties:
                    status:
                      type: string
                      enum:
                        - PENDING
                        - SHIPPED
                """);

        String newSpec = specWithSchema("""
                Order:
                  type: object
                  properties:
                    status:
                      type: string
                      enum:
                        - PENDING
                        - SHIPPED
                        - DELIVERED
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'ENUM_VALUE_ADDED')]").exists());
    }

    @Test
    void enumValueRemoved_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                Order:
                  type: object
                  properties:
                    status:
                      type: string
                      enum:
                        - PENDING
                        - SHIPPED
                        - CANCELLED
                """);

        String newSpec = specWithSchema("""
                Order:
                  type: object
                  properties:
                    status:
                      type: string
                      enum:
                        - PENDING
                        - SHIPPED
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'ENUM_VALUE_REMOVED')]").exists());
    }

    @Test
    void nestedObjectPropertyAdded_detectedAsObjectPropertyAdded() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    address:
                      type: object
                      properties:
                        street:
                          type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    address:
                      type: object
                      properties:
                        street:
                          type: string
                        city:
                          type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'OBJECT_PROPERTY_ADDED' && @.propertyPath == 'User.address.city')]").exists());
    }

    @Test
    void nestedObjectPropertyRemoved_detectedAsObjectPropertyRemoved() throws Exception {
        String oldSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    address:
                      type: object
                      properties:
                        street:
                          type: string
                        zip:
                          type: string
                """);

        String newSpec = specWithSchema("""
                User:
                  type: object
                  properties:
                    address:
                      type: object
                      properties:
                        street:
                          type: string
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'OBJECT_PROPERTY_REMOVED' && @.propertyPath == 'User.address.zip')]").exists());
    }

    @Test
    void arrayItemTypeChanged_detectedAsSchemaDiff() throws Exception {
        String oldSpec = specWithSchema("""
                Playlist:
                  type: object
                  properties:
                    tags:
                      type: array
                      items:
                        type: string
                """);

        String newSpec = specWithSchema("""
                Playlist:
                  type: object
                  properties:
                    tags:
                      type: array
                      items:
                        type: integer
                """);

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs[?(@.changeType == 'ARRAY_ITEM_TYPE_CHANGED' && @.oldType == 'string' && @.newType == 'integer')]").exists());
    }

    @Test
    void noSchemas_producesEmptySchemaDiffs() throws Exception {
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

        String body = objectMapper.writeValueAsString(Map.of("oldSpec", oldSpec, "newSpec", newSpec));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemaDiffs").isArray())
                .andExpect(jsonPath("$.schemaDiffs").isEmpty());
    }
}
