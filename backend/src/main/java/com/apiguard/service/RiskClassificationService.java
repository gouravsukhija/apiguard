package com.apiguard.service;

import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.GovernanceIssueDto;
import com.apiguard.dto.RiskSummaryDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskClassificationService {

    public RiskSummaryDto classify(List<BreakingChangeDto> breakingChanges, List<GovernanceIssueDto> governanceIssues) {
        boolean hasBreakingChanges = !breakingChanges.isEmpty();
        String riskLevel = hasBreakingChanges ? "HIGH" : "LOW";

        return new RiskSummaryDto(
                riskLevel,
                breakingChanges.size(),
                governanceIssues.size(),
                hasBreakingChanges
        );
    }
}
