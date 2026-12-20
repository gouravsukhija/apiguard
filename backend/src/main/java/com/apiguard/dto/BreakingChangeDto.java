package com.apiguard.dto;

public class BreakingChangeDto {

    private String type;
    private String entityType;
    private String path;
    private String method;
    private String description;
    
    public BreakingChangeDto() {}

    public BreakingChangeDto(String type, String entityType, String path, String method, String description) {
        this.type = type;
        this.entityType = entityType;
        this.path = path;
        this.method = method;
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
