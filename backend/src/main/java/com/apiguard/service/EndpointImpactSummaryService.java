package com.apiguard.service;

import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.EndpointImpactDto;
import com.apiguard.dto.GovernanceIssueDto;
import com.apiguard.dto.SchemaImpactDto;

import java.util.List;

public interface EndpointImpactSummaryService {
    List<EndpointImpactDto> summarize(
            List<SchemaImpactDto> schemaImpacts,
            List<BreakingChangeDto> breakingChanges,
            List<GovernanceIssueDto> governanceIssues);
}
