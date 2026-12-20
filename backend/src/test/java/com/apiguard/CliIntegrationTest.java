package com.apiguard;

import com.apiguard.cli.ApiguardCliRunner;
import com.apiguard.cli.CliOutputRenderer;
import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.service.CiCdAnalysisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CliIntegrationTest {

    @Autowired ApiguardCliRunner runner;
    @Autowired CliOutputRenderer renderer;
    @Autowired CiCdAnalysisService ciCdAnalysisService;
    @Autowired ObjectMapper objectMapper;

    @TempDir Path tempDir;

    private static final String PASS_OLD_SPEC = """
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

    private static final String PASS_NEW_SPEC = """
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

    private static final String FAIL_OLD_SPEC = """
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

    private static final String FAIL_NEW_SPEC = """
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

    // Test 1: PASS scenario returns exit code 0
    @Test
    void passScenario_returnsExitCode0() throws Exception {
        Path oldFile = writeSpec("old.yaml", PASS_OLD_SPEC);
        Path newFile = writeSpec("new.yaml", PASS_NEW_SPEC);

        int code = runner.run(new String[]{"analyze", "--old", oldFile.toString(), "--new", newFile.toString()});

        assertEquals(0, code);
    }

    // Test 2: FAIL scenario returns exit code 1
    @Test
    void failScenario_returnsExitCode1() throws Exception {
        Path oldFile = writeSpec("old.yaml", FAIL_OLD_SPEC);
        Path newFile = writeSpec("new.yaml", FAIL_NEW_SPEC);

        int code = runner.run(new String[]{"analyze", "--old", oldFile.toString(), "--new", newFile.toString()});

        assertEquals(1, code);
    }

    // Test 3: Missing --new argument returns exit code 2
    @Test
    void missingRequiredArg_returnsExitCode2() {
        int code = runner.run(new String[]{"analyze", "--old", "/some/nonexistent.yaml"});

        assertEquals(2, code);
    }

    // Test 4: summary output contains pipeline decision and counts
    @Test
    void summaryOutput_containsPipelineDecisionAndCounts() {
        CiCdAnalysisResultDto result = ciCdAnalysisService.analyze(
                new AnalyzeRequest(FAIL_OLD_SPEC, FAIL_NEW_SPEC));

        String output = renderer.renderSummary(result);

        assertThat(output).contains("APIGuard Analysis Summary");
        assertThat(output).contains("Pipeline Decision: FAIL");
        assertThat(output).contains("Breaking Changes: 1");
        assertThat(output).contains("Overall Risk: HIGH");
        assertThat(output).contains("Governance Issues:");
        assertThat(output).contains("Impacted Endpoints:");
        assertThat(output).contains("Suggested Actions:");
    }

    // Test 5: markdown output contains the APIGuard markdown summary heading
    @Test
    void markdownOutput_containsMarkdownSummaryHeading() {
        CiCdAnalysisResultDto result = ciCdAnalysisService.analyze(
                new AnalyzeRequest(FAIL_OLD_SPEC, FAIL_NEW_SPEC));

        String output = renderer.renderMarkdown(result);

        assertThat(output).contains("# APIGuard Analysis Summary");
        assertThat(output).contains("## Pipeline Decision");
        assertThat(output).contains("## Breaking Changes");
    }

    // Test 6: json output contains pipelineDecision and analysisSummary fields
    @Test
    void jsonOutput_containsPipelineDecisionAndAnalysisSummary() {
        CiCdAnalysisResultDto result = ciCdAnalysisService.analyze(
                new AnalyzeRequest(FAIL_OLD_SPEC, FAIL_NEW_SPEC));

        String output = renderer.renderJson(result, objectMapper);

        assertThat(output).contains("\"pipelineDecision\"");
        assertThat(output).contains("\"analysisSummary\"");
        assertThat(output).contains("\"status\"");
        assertThat(output).contains("\"breakingChangeCount\"");
    }

    // Test 7: --save-markdown writes the markdown summary to the given file
    @Test
    void saveMarkdown_writesFileWithMarkdownContent() throws Exception {
        Path oldFile = writeSpec("old.yaml", FAIL_OLD_SPEC);
        Path newFile = writeSpec("new.yaml", FAIL_NEW_SPEC);
        Path mdFile = tempDir.resolve("output.md");

        runner.run(new String[]{
                "analyze",
                "--old", oldFile.toString(),
                "--new", newFile.toString(),
                "--save-markdown", mdFile.toString()
        });

        assertThat(mdFile).exists();
        String content = Files.readString(mdFile);
        assertThat(content).contains("# APIGuard Analysis Summary");
    }

    // Test 8: --save-json writes the full CiCdAnalysisResultDto JSON to the given file
    @Test
    void saveJson_writesFileWithJsonContent() throws Exception {
        Path oldFile = writeSpec("old.yaml", PASS_OLD_SPEC);
        Path newFile = writeSpec("new.yaml", PASS_NEW_SPEC);
        Path jsonFile = tempDir.resolve("output.json");

        runner.run(new String[]{
                "analyze",
                "--old", oldFile.toString(),
                "--new", newFile.toString(),
                "--save-json", jsonFile.toString()
        });

        assertThat(jsonFile).exists();
        String content = Files.readString(jsonFile);
        assertThat(content).contains("\"pipelineDecision\"");
        assertThat(content).contains("\"analysisSummary\"");
        assertThat(content).contains("\"markdownSummary\"");
    }

    private Path writeSpec(String filename, String content) throws Exception {
        Path file = tempDir.resolve(filename);
        Files.writeString(file, content);
        return file;
    }
}
