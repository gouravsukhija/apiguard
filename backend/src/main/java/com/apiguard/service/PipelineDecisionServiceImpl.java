package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.PipelineDecisionDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class PipelineDecisionServiceImpl implements PipelineDecisionService {

    @Override
    public PipelineDecisionDto decide(AnalysisSummaryDto summary) {
        Set<String> reasons = new LinkedHashSet<>();

        if (summary.getBreakingChangeCount() > 0) {
            reasons.add("Breaking changes detected");
        }

        if ("HIGH".equals(summary.getOverallRiskLevel())) {
            reasons.add("Overall API risk classified as HIGH");
        }

        if (summary.getHighRiskEndpointCount() > 0) {
            reasons.add("One or more endpoints are classified as HIGH risk");
        }

        String status = reasons.isEmpty() ? "PASS" : "FAIL";
        return new PipelineDecisionDto(status, new ArrayList<>(reasons));
    }
}
