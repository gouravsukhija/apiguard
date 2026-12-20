package com.apiguard.dto;

public class ImpactedOperationDto {

    private String path;
    private String method;
    private String usageType;
    private String mediaType;

    public ImpactedOperationDto() {}

    public ImpactedOperationDto(String path, String method, String usageType, String mediaType) {
        this.path = path;
        this.method = method;
        this.usageType = usageType;
        this.mediaType = mediaType;
    }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getUsageType() { return usageType; }
    public void setUsageType(String usageType) { this.usageType = usageType; }

    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
}
