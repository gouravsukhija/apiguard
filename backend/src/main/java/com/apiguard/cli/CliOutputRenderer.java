package com.apiguard.cli;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.dto.PipelineDecisionDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class CliOutputRenderer {

    public String renderSummary(CiCdAnalysisResultDto result) {
        AnalysisSummaryDto summary = result.getAnalysisSummary();
        PipelineDecisionDto decision = result.getPipelineDecision();

        StringBuilder sb = new StringBuilder();
        sb.append("APIGuard Analysis Summary\n");
        sb.append("Pipeline Decision: ").append(decision.getStatus()).append("\n");

        if (decision.getReasons() != null && !decision.getReasons().isEmpty()) {
            sb.append("Reasons:\n");
            for (String reason : decision.getReasons()) {
                sb.append("* ").append(reason).append("\n");
            }
        }

        sb.append("Overall Risk: ").append(summary.getOverallRiskLevel()).append("\n");
        sb.append("Breaking Changes: ").append(summary.getBreakingChangeCount()).append("\n");
        sb.append("Governance Issues: ").append(summary.getGovernanceIssueCount()).append("\n");
        sb.append("Impacted Endpoints: ").append(summary.getEndpointImpactCount()).append("\n");
        sb.append("High-Risk Endpoints: ").append(summary.getHighRiskEndpointCount()).append("\n");
        sb.append("Suggested Actions: ").append(summary.getSuggestionCount());

        return sb.toString();
    }

    public String renderMarkdown(CiCdAnalysisResultDto result) {
        return result.getMarkdownSummary();
    }

    public String renderJson(CiCdAnalysisResultDto result, ObjectMapper objectMapper) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize result as JSON", e);
        }
    }
}
