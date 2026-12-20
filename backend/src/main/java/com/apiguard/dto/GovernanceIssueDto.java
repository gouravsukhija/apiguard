package com.apiguard.dto;

public class GovernanceIssueDto {

    private String ruleId;
    private String entityType;
    private String path;
    private String method;
    private String message;
    private String severity;

    public GovernanceIssueDto() {}

    public GovernanceIssueDto(String ruleId, String entityType, String path, String message, String severity) {
        this.ruleId = ruleId;
        this.entityType = entityType;
        this.path = path;
        this.message = message;
        this.severity = severity;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
