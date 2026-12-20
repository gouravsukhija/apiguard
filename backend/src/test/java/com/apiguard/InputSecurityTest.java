package com.apiguard;

import com.apiguard.service.SpecReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InputSecurityTest {
    private static final String SPEC = "openapi: 3.0.3\ninfo: {title: Items, version: '1'}\npaths: {}\n";
    @Autowired MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"paths: {}", "x-test: &label hello\nx-copy: *label", "x-test: !custom value",
            "x-test: {$ref: 'other.yaml#/components/schemas/Item'}", "x-test: {$ref: 'https://example.invalid/model'}",
            "---\nopenapi: 3.0.3", "x-test: ["})
    void rejectsUnsupportedInput(String extra) {
        assertThatIllegalArgumentException().isThrownBy(() -> SpecReader.parse(SPEC + extra));
    }

    @Test
    void rejectsMissingMetadataAndUnsupportedVersion() {
        assertThatIllegalArgumentException().isThrownBy(() -> SpecReader.parse("openapi: 3.0.3\npaths: {}"));
        assertThatIllegalArgumentException().isThrownBy(() -> SpecReader.parse(SPEC.replace("3.0.3", "3.1.0")));
    }

    @Test
    void rejectsOversizeAndDeepInput() {
        assertThatIllegalArgumentException().isThrownBy(() -> SpecReader.parse(SPEC + "x-test: " + "a".repeat(SpecReader.MAX_BYTES)));
        assertThatIllegalArgumentException().isThrownBy(() -> SpecReader.parse(SPEC + "x-test: " + "[".repeat(70) + "]".repeat(70)));
    }

    @Test
    void acceptsJsonAndLocalCircularReferences() {
        assertThat(SpecReader.parse("""
                {"openapi":"3.0.3","info":{"title":"Tree","version":"1"},"paths":{},
                 "components":{"schemas":{"Node":{"type":"object","properties":{"child":{"$ref":"#/components/schemas/Node"}}}}}}
                """).getComponents().getSchemas()).containsKey("Node");
    }

    @Test
    void rejectsOversizeEnvelopeBeforeConversion() throws Exception {
        mvc.perform(post("/api/v1/ci-analyze").contentType(MediaType.APPLICATION_JSON)
                .content(" ".repeat(6 * 1024 * 1024 + 1))).andExpect(status().isPayloadTooLarge());
    }

    @Test
    void returnsSanitizedBadRequest() throws Exception {
        mvc.perform(post("/api/v1/analyze-change").contentType(MediaType.APPLICATION_JSON)
                .content("{\"oldSpec\":\"private-marker\",\"newSpec\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(result -> assertThat(result.getResponse().getContentAsString()).doesNotContain("private-marker"));
    }
}
