package com.apiguard.dto;

public class SuggestionDto {

    private String suggestionType;
    private String scope;
    private String path;
    private String method;
    private String message;
    private String priority;

    public SuggestionDto() {}

    public SuggestionDto(String suggestionType, String path, String message, String priority) {
        this.suggestionType = suggestionType;
        this.path = path;
        this.message = message;
        this.priority = priority;
    }

    public String getSuggestionType() { return suggestionType; }
    public void setSuggestionType(String suggestionType) { this.suggestionType = suggestionType; }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}
