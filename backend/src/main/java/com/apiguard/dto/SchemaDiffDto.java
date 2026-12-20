package com.apiguard.dto;

public class SchemaDiffDto {

    private String changeType;
    private String schemaName;
    private String propertyPath;
    private String oldType;
    private String newType;
    private String description;
    private Boolean newRequired;

    public Boolean getNewRequired() { return newRequired; }
    public void setNewRequired(Boolean newRequired) { this.newRequired = newRequired; }

    public SchemaDiffDto() {}

    public SchemaDiffDto(String changeType, String schemaName, String propertyPath,
                         String oldType, String newType, String description) {
        this.changeType = changeType;
        this.schemaName = schemaName;
        this.propertyPath = propertyPath;
        this.oldType = oldType;
        this.newType = newType;
        this.description = description;
    }

    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }

    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }

    public String getPropertyPath() { return propertyPath; }
    public void setPropertyPath(String propertyPath) { this.propertyPath = propertyPath; }

    public String getOldType() { return oldType; }
    public void setOldType(String oldType) { this.oldType = oldType; }

    public String getNewType() { return newType; }
    public void setNewType(String newType) { this.newType = newType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
