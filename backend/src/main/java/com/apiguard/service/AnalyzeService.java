package com.apiguard.service;

import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.AnalyzeResponse;
import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.EndpointImpactDto;
import com.apiguard.dto.GovernanceIssueDto;
import com.apiguard.dto.RiskSummaryDto;
import com.apiguard.dto.SchemaImpactDto;
import com.apiguard.dto.SchemaDiffDto;
import com.apiguard.dto.SemanticDiffDto;
import com.apiguard.dto.SuggestionDto;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyzeService {

    private final SemanticDiffService semanticDiffService;
    private final SchemaDiffService schemaDiffService;
    private final RequestResponseAnalysisService requestResponseAnalysisService;
    private final BreakingChangeService breakingChangeService;
    private final GovernanceService governanceService;
    private final EndpointImpactSummaryService endpointImpactSummaryService;
    private final RiskClassificationService riskClassificationService;
    private final AISuggestionService aiSuggestionService;

    public AnalyzeService(SemanticDiffService semanticDiffService,
                          SchemaDiffService schemaDiffService,
                          RequestResponseAnalysisService requestResponseAnalysisService,
                          BreakingChangeService breakingChangeService,
                          GovernanceService governanceService,
                          EndpointImpactSummaryService endpointImpactSummaryService,
                          RiskClassificationService riskClassificationService,
                          AISuggestionService aiSuggestionService) {
        this.semanticDiffService = semanticDiffService;
        this.schemaDiffService = schemaDiffService;
        this.requestResponseAnalysisService = requestResponseAnalysisService;
        this.breakingChangeService = breakingChangeService;
        this.governanceService = governanceService;
        this.endpointImpactSummaryService = endpointImpactSummaryService;
        this.riskClassificationService = riskClassificationService;
        this.aiSuggestionService = aiSuggestionService;
    }

    public AnalyzeResponse analyze(AnalyzeRequest request) {
        OpenAPI oldApi = parseSpec(request.getOldSpec());
        OpenAPI newApi = parseSpec(request.getNewSpec());

        List<SemanticDiffDto> changes = semanticDiffService.computeDiff(
                request.getOldSpec(), request.getNewSpec());
        List<SchemaDiffDto> schemaDiffs = schemaDiffService.computeSchemaDiff(
                request.getOldSpec(), request.getNewSpec());
        List<SchemaImpactDto> schemaImpacts = requestResponseAnalysisService.analyze(
                oldApi, newApi, schemaDiffs);
        List<BreakingChangeDto> breakingChanges = breakingChangeService.classify(changes, schemaImpacts);
        List<GovernanceIssueDto> governanceIssues = governanceService.analyze(request.getNewSpec());
        List<EndpointImpactDto> endpointImpacts = endpointImpactSummaryService.summarize(
                schemaImpacts, breakingChanges, governanceIssues);
        RiskSummaryDto riskSummary = riskClassificationService.classify(breakingChanges, governanceIssues);
        List<SuggestionDto> suggestions = aiSuggestionService.suggest(
                schemaDiffs, schemaImpacts, breakingChanges, governanceIssues, endpointImpacts, riskSummary);

        return new AnalyzeResponse(changes, schemaDiffs, schemaImpacts, endpointImpacts,
                breakingChanges, governanceIssues, riskSummary, suggestions);
    }

    private OpenAPI parseSpec(String spec) {
        ParseOptions options = new ParseOptions();
        options.setResolve(false);
        SwaggerParseResult result = new OpenAPIV3Parser().readContents(spec, null, options);
        if (result == null || result.getOpenAPI() == null) {
            String messages = result != null && result.getMessages() != null
                    ? String.join("; ", result.getMessages()) : "no details available";
            throw new IllegalArgumentException("Failed to parse OpenAPI spec: " + messages);
        }
        return result.getOpenAPI();
    }
}
