package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.AnalyzeResponse;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.dto.PipelineDecisionDto;
import org.springframework.stereotype.Service;

@Service
public class CiCdAnalysisServiceImpl implements CiCdAnalysisService {

    private final AnalyzeService analyzeService;
    private final AnalysisSummaryService analysisSummaryService;
    private final PipelineDecisionService pipelineDecisionService;
    private final MarkdownSummaryService markdownSummaryService;

    public CiCdAnalysisServiceImpl(AnalyzeService analyzeService,
                                    AnalysisSummaryService analysisSummaryService,
                                    PipelineDecisionService pipelineDecisionService,
                                    MarkdownSummaryService markdownSummaryService) {
        this.analyzeService = analyzeService;
        this.analysisSummaryService = analysisSummaryService;
        this.pipelineDecisionService = pipelineDecisionService;
        this.markdownSummaryService = markdownSummaryService;
    }

    @Override
    public CiCdAnalysisResultDto analyze(AnalyzeRequest request) {
        AnalyzeResponse analyzeResponse = analyzeService.analyze(request);
        AnalysisSummaryDto summary = analysisSummaryService.summarize(analyzeResponse);
        PipelineDecisionDto decision = pipelineDecisionService.decide(summary);
        String markdown = markdownSummaryService.generateMarkdown(analyzeResponse, summary, decision);

        CiCdAnalysisResultDto result = new CiCdAnalysisResultDto();
        result.setAnalyzeResponse(analyzeResponse);
        result.setAnalysisSummary(summary);
        result.setPipelineDecision(decision);
        result.setMarkdownSummary(markdown);
        return result;
    }
}
