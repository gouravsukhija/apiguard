package com.apiguard.dto;

public class SchemaImpactDetailDto {

    private boolean breaking;

    public boolean isBreaking() { return breaking; }
    public void setBreaking(boolean breaking) { this.breaking = breaking; }

    private String schemaName;
    private String propertyPath;
    private String changeType;
    private String description;

    public SchemaImpactDetailDto() {}

    public SchemaImpactDetailDto(String schemaName, String propertyPath, String changeType, String description) {
        this.schemaName = schemaName;
        this.propertyPath = propertyPath;
        this.changeType = changeType;
        this.description = description;
    }

    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }

    public String getPropertyPath() { return propertyPath; }
    public void setPropertyPath(String propertyPath) { this.propertyPath = propertyPath; }

    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
