package com.apiguard.dto;

public class CiCdAnalysisResultDto {

    private AnalyzeResponse analyzeResponse;
    private AnalysisSummaryDto analysisSummary;
    private PipelineDecisionDto pipelineDecision;
    private String markdownSummary;

    public CiCdAnalysisResultDto() {}

    public AnalyzeResponse getAnalyzeResponse() { return analyzeResponse; }
    public void setAnalyzeResponse(AnalyzeResponse analyzeResponse) { this.analyzeResponse = analyzeResponse; }

    public AnalysisSummaryDto getAnalysisSummary() { return analysisSummary; }
    public void setAnalysisSummary(AnalysisSummaryDto analysisSummary) { this.analysisSummary = analysisSummary; }

    public PipelineDecisionDto getPipelineDecision() { return pipelineDecision; }
    public void setPipelineDecision(PipelineDecisionDto pipelineDecision) { this.pipelineDecision = pipelineDecision; }

    public String getMarkdownSummary() { return markdownSummary; }
    public void setMarkdownSummary(String markdownSummary) { this.markdownSummary = markdownSummary; }
}
