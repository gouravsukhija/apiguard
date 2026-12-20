package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.AnalyzeResponse;
import org.springframework.stereotype.Service;

@Service
public class AnalysisSummaryServiceImpl implements AnalysisSummaryService {

    @Override
    public AnalysisSummaryDto summarize(AnalyzeResponse analyzeResponse) {
        String overallRiskLevel = analyzeResponse.getRiskSummary() != null
                ? analyzeResponse.getRiskSummary().getRiskLevel()
                : "LOW";

        int breakingChangeCount = analyzeResponse.getBreakingChanges() != null
                ? analyzeResponse.getBreakingChanges().size() : 0;

        int governanceIssueCount = analyzeResponse.getGovernanceIssues() != null
                ? analyzeResponse.getGovernanceIssues().size() : 0;

        int highRiskEndpointCount = analyzeResponse.getEndpointImpacts() != null
                ? (int) analyzeResponse.getEndpointImpacts().stream()
                        .filter(ep -> "HIGH".equals(ep.getRiskLevel()))
                        .count()
                : 0;

        int endpointImpactCount = analyzeResponse.getEndpointImpacts() != null
                ? analyzeResponse.getEndpointImpacts().size() : 0;

        int suggestionCount = analyzeResponse.getSuggestions() != null
                ? analyzeResponse.getSuggestions().size() : 0;

        return new AnalysisSummaryDto(
                overallRiskLevel,
                breakingChangeCount,
                governanceIssueCount,
                highRiskEndpointCount,
                endpointImpactCount,
                suggestionCount,
                breakingChangeCount > 0
        );
    }
}
