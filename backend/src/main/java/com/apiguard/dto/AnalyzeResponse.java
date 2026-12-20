package com.apiguard.dto;

import java.util.List;

public class AnalyzeResponse {

    private List<SemanticDiffDto> changes;
    private List<SchemaDiffDto> schemaDiffs;
    private List<SchemaImpactDto> schemaImpacts;
    private List<EndpointImpactDto> endpointImpacts;
    private List<BreakingChangeDto> breakingChanges;
    private List<GovernanceIssueDto> governanceIssues;
    private RiskSummaryDto riskSummary;
    private List<SuggestionDto> suggestions;

    public AnalyzeResponse() {}

    public AnalyzeResponse(
            List<SemanticDiffDto> changes,
            List<SchemaDiffDto> schemaDiffs,
            List<SchemaImpactDto> schemaImpacts,
            List<EndpointImpactDto> endpointImpacts,
            List<BreakingChangeDto> breakingChanges,
            List<GovernanceIssueDto> governanceIssues,
            RiskSummaryDto riskSummary,
            List<SuggestionDto> suggestions) {
        this.changes = changes;
        this.schemaDiffs = schemaDiffs;
        this.schemaImpacts = schemaImpacts;
        this.endpointImpacts = endpointImpacts;
        this.breakingChanges = breakingChanges;
        this.governanceIssues = governanceIssues;
        this.riskSummary = riskSummary;
        this.suggestions = suggestions;
    }

    public List<SemanticDiffDto> getChanges() { return changes; }
    public void setChanges(List<SemanticDiffDto> changes) { this.changes = changes; }

    public List<SchemaDiffDto> getSchemaDiffs() { return schemaDiffs; }
    public void setSchemaDiffs(List<SchemaDiffDto> schemaDiffs) { this.schemaDiffs = schemaDiffs; }

    public List<SchemaImpactDto> getSchemaImpacts() { return schemaImpacts; }
    public void setSchemaImpacts(List<SchemaImpactDto> schemaImpacts) { this.schemaImpacts = schemaImpacts; }

    public List<EndpointImpactDto> getEndpointImpacts() { return endpointImpacts; }
    public void setEndpointImpacts(List<EndpointImpactDto> endpointImpacts) { this.endpointImpacts = endpointImpacts; }

    public List<BreakingChangeDto> getBreakingChanges() { return breakingChanges; }
    public void setBreakingChanges(List<BreakingChangeDto> breakingChanges) { this.breakingChanges = breakingChanges; }

    public List<GovernanceIssueDto> getGovernanceIssues() { return governanceIssues; }
    public void setGovernanceIssues(List<GovernanceIssueDto> governanceIssues) { this.governanceIssues = governanceIssues; }

    public RiskSummaryDto getRiskSummary() { return riskSummary; }
    public void setRiskSummary(RiskSummaryDto riskSummary) { this.riskSummary = riskSummary; }

    public List<SuggestionDto> getSuggestions() { return suggestions; }
    public void setSuggestions(List<SuggestionDto> suggestions) { this.suggestions = suggestions; }
}
