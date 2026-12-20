package com.apiguard;

import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.service.CiCdAnalysisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CompatibilityPolicyIntegrationTest {
    @Autowired CiCdAnalysisService service;

    private static final String BASE = """
            openapi: 3.0.3
            info: {title: Items, version: '1'}
            paths:
              /items:
                post:
                  summary: Create
                  description: Create an item
                  responses:
                    '200': {description: OK}
            """;

    private static final String CONTENT = "{application/json: {schema: {$ref: '#/components/schemas/Item'}}}";

    private String schema(String usage, String fields) {
        String spec = BASE;
        if (usage.contains("request")) {
            spec = spec.replace("responses:", "requestBody: {content: " + CONTENT + "}\n      responses:");
        }
        if (usage.contains("response")) {
            spec = spec.replace("{description: OK}", "{description: OK, content: " + CONTENT + "}");
        }
        return spec + "components:\n  schemas:\n    Item: {type: object, " + fields + "}\n";
    }

    private CiCdAnalysisResultDto check(String before, String after, boolean blocked) {
        var result = service.analyze(new AnalyzeRequest(before, after));
        assertThat(result.getPipelineDecision().getStatus()).isEqualTo(blocked ? "FAIL" : "PASS");
        assertThat(result.getAnalysisSummary().getOverallRiskLevel()).isEqualTo(blocked ? "HIGH" : "LOW");
        assertThat(result.getAnalysisSummary().getBreakingChangeCount()).isEqualTo(blocked ? 1 : 0);
        assertThat(result.getAnalysisSummary().getHighRiskEndpointCount()).isEqualTo(blocked ? 1 : 0);
        return result;
    }

    @ParameterizedTest
    @CsvSource({"query,true", "header,true", "cookie,true", "query,false"})
    void addedParameter(String location, boolean required) {
        String parameter = "parameters: [{name: q, in: " + location
                + ", required: " + required + ", schema: {type: string}}]";
        check(BASE, BASE.replace("responses:", parameter + "\n      responses:"), required);
        String inherited = BASE.replace("post:", parameter + "\n    post:");
        check(BASE, inherited, required);
        check(BASE, inherited.replace("responses:", parameter.replace("required: true", "required: false")
                + "\n      responses:"), false);
    }

    @Test
    void replacingStatusAndRequiringBodyBlockIndependently() {
        var result = check(BASE, BASE.replace("'200'", "'204'"), true);
        assertThat(result.getAnalyzeResponse().getBreakingChanges().get(0).getType()).isEqualTo("RESPONSE_REMOVED");
        check(BASE, BASE.replace("responses:", "requestBody: {required: true, content: {application/json: "
                + "{schema: {type: string}}}}\n      responses:"), true);
        check(BASE, BASE + "        '204': {description: Empty}\n", false);
    }

    @ParameterizedTest
    @CsvSource({"request,true,false", "response,false,true", "request-response,true,true"})
    void requirednessFollowsUsage(String usage, boolean tighten, boolean relax) {
        String fields = "properties: {id: {type: string}}";
        String optional = schema(usage, fields);
        String required = schema(usage, fields + ", required: [id]");
        check(schema(usage, "properties: {}"), required, tighten);
        check(optional, required, tighten);
        var result = check(required, optional, relax);
        var endpoint = result.getAnalyzeResponse().getEndpointImpacts().get(0);
        if (usage.contains("request")) {
            assertThat(endpoint.getRequestImpacts().get(0).isBreaking()).isFalse();
            assertThat(result.getAnalyzeResponse().getSuggestions())
                    .noneMatch(s -> "REVIEW_REQUEST_COMPATIBILITY".equals(s.getSuggestionType()));
        }
        if (usage.contains("response")) assertThat(endpoint.getResponseImpacts().get(0).isBreaking()).isTrue();
    }

    @Test
    void removedComponentRetainsPreviousUsage() {
        check(schema("response", "properties: {id: {type: string}}"), BASE, true);
    }

    @Test
    void nestedRemovalAndArrayTypeChangeBlock() {
        String nested = schema("response", "properties: {x: {type: object, properties: {id: {type: string}}}}");
        check(nested, nested.replace("id: {type: string}", ""), true);
        String array = schema("request", "properties: {x: {type: array, items: {type: string}}}");
        check(array, array.replace("type: string", "type: integer"), true);
    }
}
