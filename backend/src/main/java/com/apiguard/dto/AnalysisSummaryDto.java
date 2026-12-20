package com.apiguard.dto;

public class AnalysisSummaryDto {

    private String overallRiskLevel;
    private int breakingChangeCount;
    private int governanceIssueCount;
    private int highRiskEndpointCount;
    private int endpointImpactCount;
    private int suggestionCount;
    private boolean hasBreakingChanges;

    public AnalysisSummaryDto() {}

    public AnalysisSummaryDto(String overallRiskLevel, int breakingChangeCount, int governanceIssueCount,
                               int highRiskEndpointCount, int endpointImpactCount, int suggestionCount,
                               boolean hasBreakingChanges) {
        this.overallRiskLevel = overallRiskLevel;
        this.breakingChangeCount = breakingChangeCount;
        this.governanceIssueCount = governanceIssueCount;
        this.highRiskEndpointCount = highRiskEndpointCount;
        this.endpointImpactCount = endpointImpactCount;
        this.suggestionCount = suggestionCount;
        this.hasBreakingChanges = hasBreakingChanges;
    }

    public String getOverallRiskLevel() { return overallRiskLevel; }
    public void setOverallRiskLevel(String overallRiskLevel) { this.overallRiskLevel = overallRiskLevel; }

    public int getBreakingChangeCount() { return breakingChangeCount; }
    public void setBreakingChangeCount(int breakingChangeCount) { this.breakingChangeCount = breakingChangeCount; }

    public int getGovernanceIssueCount() { return governanceIssueCount; }
    public void setGovernanceIssueCount(int governanceIssueCount) { this.governanceIssueCount = governanceIssueCount; }

    public int getHighRiskEndpointCount() { return highRiskEndpointCount; }
    public void setHighRiskEndpointCount(int highRiskEndpointCount) { this.highRiskEndpointCount = highRiskEndpointCount; }

    public int getEndpointImpactCount() { return endpointImpactCount; }
    public void setEndpointImpactCount(int endpointImpactCount) { this.endpointImpactCount = endpointImpactCount; }

    public int getSuggestionCount() { return suggestionCount; }
    public void setSuggestionCount(int suggestionCount) { this.suggestionCount = suggestionCount; }

    public boolean isHasBreakingChanges() { return hasBreakingChanges; }
    public void setHasBreakingChanges(boolean hasBreakingChanges) { this.hasBreakingChanges = hasBreakingChanges; }
}
