package com.apiguard.dto;

import java.util.List;

public class EndpointImpactDto {

    private String path;
    private String method;
    private List<SchemaImpactDetailDto> requestImpacts;
    private List<SchemaImpactDetailDto> responseImpacts;
    private List<BreakingChangeDto> breakingChanges;
    private List<GovernanceIssueDto> governanceIssues;
    private String riskLevel;

    public EndpointImpactDto() {}

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public List<SchemaImpactDetailDto> getRequestImpacts() { return requestImpacts; }
    public void setRequestImpacts(List<SchemaImpactDetailDto> requestImpacts) { this.requestImpacts = requestImpacts; }

    public List<SchemaImpactDetailDto> getResponseImpacts() { return responseImpacts; }
    public void setResponseImpacts(List<SchemaImpactDetailDto> responseImpacts) { this.responseImpacts = responseImpacts; }

    public List<BreakingChangeDto> getBreakingChanges() { return breakingChanges; }
    public void setBreakingChanges(List<BreakingChangeDto> breakingChanges) { this.breakingChanges = breakingChanges; }

    public List<GovernanceIssueDto> getGovernanceIssues() { return governanceIssues; }
    public void setGovernanceIssues(List<GovernanceIssueDto> governanceIssues) { this.governanceIssues = governanceIssues; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}
