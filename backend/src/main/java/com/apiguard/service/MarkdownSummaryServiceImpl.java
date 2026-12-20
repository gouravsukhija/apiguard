package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.AnalyzeResponse;
import com.apiguard.dto.EndpointImpactDto;
import com.apiguard.dto.PipelineDecisionDto;
import com.apiguard.dto.SuggestionDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MarkdownSummaryServiceImpl implements MarkdownSummaryService {

    @Override
    public String generateMarkdown(AnalyzeResponse analyzeResponse, AnalysisSummaryDto summary,
                                   PipelineDecisionDto decision) {
        StringBuilder md = new StringBuilder();
        md.append("# APIGuard Analysis Summary\n\n");
        appendPipelineDecision(md, decision);
        appendOverallRisk(md, summary);
        appendBreakingChanges(md, summary);
        appendGovernanceIssues(md, summary);
        appendEndpointImpact(md, summary);
        appendSuggestedActions(md, analyzeResponse);
        appendHighRiskEndpoints(md, analyzeResponse);
        return md.toString().trim();
    }

    private void appendPipelineDecision(StringBuilder md, PipelineDecisionDto decision) {
        md.append("## Pipeline Decision\n\n");
        md.append(decision.getStatus()).append("\n");
        if ("FAIL".equals(decision.getStatus()) && decision.getReasons() != null
                && !decision.getReasons().isEmpty()) {
            md.append("\n**Reasons:**\n");
            for (String reason : decision.getReasons()) {
                md.append("* ").append(reason).append("\n");
            }
        }
        md.append("\n");
    }

    private void appendOverallRisk(StringBuilder md, AnalysisSummaryDto summary) {
        md.append("## Overall Risk\n\n");
        md.append(summary.getOverallRiskLevel()).append("\n\n");
    }

    private void appendBreakingChanges(StringBuilder md, AnalysisSummaryDto summary) {
        md.append("## Breaking Changes\n\n");
        int count = summary.getBreakingChangeCount();
        if (count == 0) {
            md.append("* No breaking changes\n\n");
        } else {
            md.append("* ").append(count)
              .append(count == 1 ? " breaking change detected" : " breaking changes detected")
              .append("\n\n");
        }
    }

    private void appendGovernanceIssues(StringBuilder md, AnalysisSummaryDto summary) {
        md.append("## Governance Issues\n\n");
        int count = summary.getGovernanceIssueCount();
        if (count == 0) {
            md.append("* No governance issues\n\n");
        } else {
            md.append("* ").append(count)
              .append(count == 1 ? " governance issue detected" : " governance issues detected")
              .append("\n\n");
        }
    }

    private void appendEndpointImpact(StringBuilder md, AnalysisSummaryDto summary) {
        md.append("## Endpoint Impact\n\n");
        int total = summary.getEndpointImpactCount();
        if (total == 0) {
            md.append("* No impacted endpoints\n\n");
        } else {
            int high = summary.getHighRiskEndpointCount();
            md.append("* ").append(total)
              .append(total == 1 ? " impacted endpoint" : " impacted endpoints")
              .append("\n");
            md.append("* ").append(high)
              .append(high == 1 ? " high-risk endpoint" : " high-risk endpoints")
              .append("\n\n");
        }
    }

    private void appendSuggestedActions(StringBuilder md, AnalyzeResponse analyzeResponse) {
        if (analyzeResponse.getSuggestions() == null) return;
        List<SuggestionDto> apiSuggestions = analyzeResponse.getSuggestions().stream()
                .filter(s -> "API".equals(s.getScope()))
                .collect(Collectors.toList());
        if (apiSuggestions.isEmpty()) return;
        md.append("## Suggested Actions\n\n");
        for (SuggestionDto s : apiSuggestions) {
            md.append("* ").append(labelFor(s.getSuggestionType())).append("\n");
        }
        md.append("\n");
    }

    private void appendHighRiskEndpoints(StringBuilder md, AnalyzeResponse analyzeResponse) {
        if (analyzeResponse.getEndpointImpacts() == null) return;
        List<EndpointImpactDto> highRisk = analyzeResponse.getEndpointImpacts().stream()
                .filter(ep -> "HIGH".equals(ep.getRiskLevel()))
                .collect(Collectors.toList());
        if (highRisk.isEmpty()) return;
        md.append("## High-Risk Endpoints\n\n");
        for (EndpointImpactDto ep : highRisk) {
            md.append("* ").append(ep.getMethod()).append(" ").append(ep.getPath()).append("\n");
        }
        md.append("\n");
    }

    private String labelFor(String suggestionType) {
        return switch (suggestionType) {
            case "CONSIDER_VERSION_BUMP"        -> "Consider API version bump";
            case "VALIDATE_IMPACTED_CONSUMERS"  -> "Validate impacted consumers";
            case "COMPLETE_API_DOCUMENTATION"   -> "Complete API documentation";
            case "REVIEW_RELEASE_RISK"          -> "Review release risk before publishing";
            case "REVIEW_REQUEST_COMPATIBILITY" -> "Review request compatibility";
            case "REVIEW_RESPONSE_COMPATIBILITY"-> "Review response compatibility";
            case "ADD_OPERATION_DESCRIPTION"    -> "Add operation descriptions";
            case "ADD_OPERATION_SUMMARY"        -> "Add operation summaries";
            case "ADD_PARAMETER_DESCRIPTION"    -> "Add parameter descriptions";
            default                             -> suggestionType;
        };
    }
}
