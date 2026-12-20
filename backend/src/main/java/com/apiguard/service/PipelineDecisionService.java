package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.PipelineDecisionDto;

public interface PipelineDecisionService {
    PipelineDecisionDto decide(AnalysisSummaryDto summary);
}
