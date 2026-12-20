package com.apiguard.dto;

import java.util.List;

public class SchemaImpactDto {

    private String description;
    private Boolean newRequired;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getNewRequired() { return newRequired; }
    public void setNewRequired(Boolean newRequired) { this.newRequired = newRequired; }

    private String schemaName;
    private String propertyPath;
    private String changeType;
    private List<ImpactedOperationDto> impactedOperations;

    public SchemaImpactDto() {}

    public SchemaImpactDto(String schemaName, String propertyPath, String changeType,
                           List<ImpactedOperationDto> impactedOperations) {
        this.schemaName = schemaName;
        this.propertyPath = propertyPath;
        this.changeType = changeType;
        this.impactedOperations = impactedOperations;
    }

    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }

    public String getPropertyPath() { return propertyPath; }
    public void setPropertyPath(String propertyPath) { this.propertyPath = propertyPath; }

    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }

    public List<ImpactedOperationDto> getImpactedOperations() { return impactedOperations; }
    public void setImpactedOperations(List<ImpactedOperationDto> impactedOperations) {
        this.impactedOperations = impactedOperations;
    }
}
