package com.apiguard.dto;

import java.util.List;

public class PipelineDecisionDto {

    private String status;
    private List<String> reasons;

    public PipelineDecisionDto() {}

    public PipelineDecisionDto(String status, List<String> reasons) {
        this.status = status;
        this.reasons = reasons;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
