package com.apiguard.dto;

public class RiskSummaryDto {

    private String riskLevel;
    private int breakingChangeCount;
    private int governanceIssueCount;
    private boolean hasBreakingChanges;

    public RiskSummaryDto() {}

    public RiskSummaryDto(String riskLevel, int breakingChangeCount, int governanceIssueCount, boolean hasBreakingChanges) {
        this.riskLevel = riskLevel;
        this.breakingChangeCount = breakingChangeCount;
        this.governanceIssueCount = governanceIssueCount;
        this.hasBreakingChanges = hasBreakingChanges;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public int getBreakingChangeCount() {
        return breakingChangeCount;
    }

    public void setBreakingChangeCount(int breakingChangeCount) {
        this.breakingChangeCount = breakingChangeCount;
    }

    public int getGovernanceIssueCount() {
        return governanceIssueCount;
    }

    public void setGovernanceIssueCount(int governanceIssueCount) {
        this.governanceIssueCount = governanceIssueCount;
    }

    public boolean isHasBreakingChanges() {
        return hasBreakingChanges;
    }

    public void setHasBreakingChanges(boolean hasBreakingChanges) {
        this.hasBreakingChanges = hasBreakingChanges;
    }
}
