package com.apiguard.service;

import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.EndpointImpactDto;
import com.apiguard.dto.GovernanceIssueDto;
import com.apiguard.dto.RiskSummaryDto;
import com.apiguard.dto.SchemaDiffDto;
import com.apiguard.dto.SchemaImpactDto;
import com.apiguard.dto.SuggestionDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class AISuggestionService {

    private static final Set<String> DOCUMENTATION_RULE_IDS = Set.of(
            "MISSING_OPERATION_DESCRIPTION", "MISSING_OPERATION_SUMMARY", "MISSING_PARAMETER_DESCRIPTION"
    );

    public List<SuggestionDto> suggest(
            List<SchemaDiffDto> schemaDiffs,
            List<SchemaImpactDto> schemaImpacts,
            List<BreakingChangeDto> breakingChanges,
            List<GovernanceIssueDto> governanceIssues,
            List<EndpointImpactDto> endpointImpacts,
            RiskSummaryDto riskSummary) {

        Set<String> seen = new LinkedHashSet<>();
        List<SuggestionDto> suggestions = new ArrayList<>();

        generateApiLevelSuggestions(breakingChanges, governanceIssues, endpointImpacts, riskSummary, suggestions, seen);
        generateEndpointLevelSuggestions(endpointImpacts, suggestions, seen);

        return suggestions;
    }

    private void generateApiLevelSuggestions(
            List<BreakingChangeDto> breakingChanges,
            List<GovernanceIssueDto> governanceIssues,
            List<EndpointImpactDto> endpointImpacts,
            RiskSummaryDto riskSummary,
            List<SuggestionDto> suggestions,
            Set<String> seen) {

        if (!breakingChanges.isEmpty() || hasHighRiskEndpoints(endpointImpacts)) {
            add(suggestions, seen, apiSuggestion(
                    "CONSIDER_VERSION_BUMP",
                    "Breaking changes were detected. Consider releasing this update as a new API version rather than a backward-compatible update.",
                    "HIGH"));
        }

        if (!breakingChanges.isEmpty() || hasHighRiskEndpoints(endpointImpacts)) {
            add(suggestions, seen, apiSuggestion(
                    "VALIDATE_IMPACTED_CONSUMERS",
                    "High-risk changes affect one or more endpoints. Validate impacted consumers before promoting this release to production.",
                    "HIGH"));
        }

        if (hasDocumentationGovernanceIssues(governanceIssues)) {
            add(suggestions, seen, apiSuggestion(
                    "COMPLETE_API_DOCUMENTATION",
                    "Documentation-related governance issues were detected. Complete summaries and descriptions before release to improve developer experience and API discoverability.",
                    "MEDIUM"));
        }

        if (riskSummary != null && "HIGH".equals(riskSummary.getRiskLevel())) {
            add(suggestions, seen, apiSuggestion(
                    "REVIEW_RELEASE_RISK",
                    "This API change has been classified as HIGH risk. Review breaking changes, impacted endpoints, and governance findings before release.",
                    "HIGH"));
        }
    }

    private void generateEndpointLevelSuggestions(
            List<EndpointImpactDto> endpointImpacts,
            List<SuggestionDto> suggestions,
            Set<String> seen) {

        for (EndpointImpactDto endpoint : endpointImpacts) {
            String path = endpoint.getPath();
            String method = endpoint.getMethod();

            if (endpointHasRequestCompatibilityRisk(endpoint)) {
                add(suggestions, seen, endpointSuggestion(
                        "REVIEW_REQUEST_COMPATIBILITY", path, method,
                        "Request contract changes may impact existing consumers of " + method + " " + path
                                + ". Review backward compatibility before release.",
                        "HIGH"));
            }

            if (endpointHasResponseCompatibilityRisk(endpoint)) {
                add(suggestions, seen, endpointSuggestion(
                        "REVIEW_RESPONSE_COMPATIBILITY", path, method,
                        "Response schema changes may impact clients consuming " + method + " " + path
                                + ". Validate downstream parsing and compatibility before release.",
                        "HIGH"));
            }

            for (GovernanceIssueDto gi : endpoint.getGovernanceIssues()) {
                switch (gi.getRuleId()) {
                    case "MISSING_OPERATION_DESCRIPTION" -> add(suggestions, seen, endpointSuggestion(
                            "ADD_OPERATION_DESCRIPTION", path, method,
                            "Add an operation description to improve API documentation quality.",
                            "MEDIUM"));
                    case "MISSING_OPERATION_SUMMARY" -> add(suggestions, seen, endpointSuggestion(
                            "ADD_OPERATION_SUMMARY", path, method,
                            "Add an operation summary to improve API discoverability and clarity.",
                            "MEDIUM"));
                    case "MISSING_PARAMETER_DESCRIPTION" -> add(suggestions, seen, endpointSuggestion(
                            "ADD_PARAMETER_DESCRIPTION", path, method,
                            "Add a parameter description to improve consumer understanding.",
                            "LOW"));
                }
            }
        }
    }

    private boolean hasHighRiskEndpoints(List<EndpointImpactDto> endpointImpacts) {
        return endpointImpacts.stream().anyMatch(ep -> "HIGH".equals(ep.getRiskLevel()));
    }

    private boolean hasDocumentationGovernanceIssues(List<GovernanceIssueDto> governanceIssues) {
        return governanceIssues.stream().anyMatch(gi -> DOCUMENTATION_RULE_IDS.contains(gi.getRuleId()));
    }

    private boolean endpointHasRequestCompatibilityRisk(EndpointImpactDto endpoint) {
        if (endpoint.getBreakingChanges().stream().anyMatch(b -> !"RESPONSE".equals(b.getEntityType()))) return true;
        return endpoint.getRequestImpacts().stream()
                .anyMatch(ri -> ri.isBreaking());
    }

    private boolean endpointHasResponseCompatibilityRisk(EndpointImpactDto endpoint) {
        if (endpoint.getBreakingChanges().stream().anyMatch(b -> "RESPONSE".equals(b.getEntityType()))) return true;
        return endpoint.getResponseImpacts().stream()
                .anyMatch(ri -> ri.isBreaking());
    }

    private SuggestionDto apiSuggestion(String type, String message, String priority) {
        SuggestionDto dto = new SuggestionDto();
        dto.setSuggestionType(type);
        dto.setScope("API");
        dto.setMessage(message);
        dto.setPriority(priority);
        return dto;
    }

    private SuggestionDto endpointSuggestion(String type, String path, String method,
                                              String message, String priority) {
        SuggestionDto dto = new SuggestionDto();
        dto.setSuggestionType(type);
        dto.setScope("ENDPOINT");
        dto.setPath(path);
        dto.setMethod(method);
        dto.setMessage(message);
        dto.setPriority(priority);
        return dto;
    }

    private void add(List<SuggestionDto> suggestions, Set<String> seen, SuggestionDto dto) {
        String key = dto.getSuggestionType()
                + ":" + (dto.getPath() != null ? dto.getPath() : "")
                + ":" + (dto.getMethod() != null ? dto.getMethod() : "");
        if (seen.add(key)) {
            suggestions.add(dto);
        }
    }
}
