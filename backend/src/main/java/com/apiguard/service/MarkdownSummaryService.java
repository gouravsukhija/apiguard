package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.AnalyzeResponse;
import com.apiguard.dto.PipelineDecisionDto;

public interface MarkdownSummaryService {
    String generateMarkdown(AnalyzeResponse analyzeResponse, AnalysisSummaryDto summary, PipelineDecisionDto decision);
}
