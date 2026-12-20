package com.apiguard.cli;

import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.service.CiCdAnalysisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import com.apiguard.service.SpecReader;
import java.nio.file.Path;

@Component
public class ApiguardCliRunner {

    private final CiCdAnalysisService ciCdAnalysisService;
    private final CliOutputRenderer renderer;
    private final ObjectMapper objectMapper;

    public ApiguardCliRunner(CiCdAnalysisService ciCdAnalysisService,
                              CliOutputRenderer renderer,
                              ObjectMapper objectMapper) {
        this.ciCdAnalysisService = ciCdAnalysisService;
        this.renderer = renderer;
        this.objectMapper = objectMapper;
    }

    public int run(String[] rawArgs) {
        try {
            CliArgs args = CliArgs.parse(rawArgs);
            args.validate();

            String oldSpec = loadFile(args.getOldPath());
            String newSpec = loadFile(args.getNewPath());

            CiCdAnalysisResultDto result = ciCdAnalysisService.analyze(new AnalyzeRequest(oldSpec, newSpec));

            String output = switch (args.getOutputMode()) {
                case "markdown" -> renderer.renderMarkdown(result);
                case "json"     -> renderer.renderJson(result, objectMapper);
                default         -> renderer.renderSummary(result);
            };
            System.out.println(output);

            if (args.getSaveMarkdown() != null) {
                Files.writeString(Path.of(args.getSaveMarkdown()), result.getMarkdownSummary(), StandardOpenOption.CREATE_NEW);
            }
            if (args.getSaveJson() != null) {
                Files.writeString(Path.of(args.getSaveJson()), renderer.renderJson(result, objectMapper), StandardOpenOption.CREATE_NEW);
            }

            return "PASS".equals(result.getPipelineDecision().getStatus()) ? 0 : 1;

        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            printUsage();
            return 2;
        } catch (Exception e) {
            System.err.println("Error: analysis or file I/O failed. Check inputs and use new output paths.");
            return 2;
        }
    }

    private String loadFile(String path) throws Exception {
        Path p = Path.of(path);
        if (!Files.isRegularFile(p)) throw new IllegalArgumentException("Input must be an existing regular file.");
        try (var input = Files.newInputStream(p)) {
            byte[] data = input.readNBytes(SpecReader.MAX_BYTES + 1);
            if (data.length > SpecReader.MAX_BYTES) throw new IllegalArgumentException("Specification exceeds 2 MiB.");
            return java.nio.charset.StandardCharsets.UTF_8.newDecoder()
                    .decode(java.nio.ByteBuffer.wrap(data)).toString();
        }
    }

    private void printUsage() {
        System.err.println("""
                Usage:
                  apiguard analyze --old <path> --new <path> \\
                    [--output summary|markdown|json] \\
                    [--save-markdown <file>] \\
                    [--save-json <file>]

                Exit codes:
                  0  PASS — no breaking changes or high-risk issues
                  1  FAIL — breaking changes or high-risk issues detected
                  2  Error — invalid arguments or file loading failure
                """);
    }
}
