package com.apiguard.dto;

import jakarta.validation.constraints.NotBlank;

public class AnalyzeRequest {

    @NotBlank(message = "oldSpec must not be blank")
    private String oldSpec;

    @NotBlank(message = "newSpec must not be blank")
    private String newSpec;

    public AnalyzeRequest() {}

    public AnalyzeRequest(String oldSpec, String newSpec) {
        this.oldSpec = oldSpec;
        this.newSpec = newSpec;
    }

    public String getOldSpec() {
        return oldSpec;
    }

    public void setOldSpec(String oldSpec) {
        this.oldSpec = oldSpec;
    }

    public String getNewSpec() {
        return newSpec;
    }

    public void setNewSpec(String newSpec) {
        this.newSpec = newSpec;
    }
}
