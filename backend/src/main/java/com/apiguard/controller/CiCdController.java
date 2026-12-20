package com.apiguard.controller;

import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.CiCdAnalysisResultDto;
import com.apiguard.service.CiCdAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ci-analyze")
public class CiCdController {

    private final CiCdAnalysisService ciCdAnalysisService;

    public CiCdController(CiCdAnalysisService ciCdAnalysisService) {
        this.ciCdAnalysisService = ciCdAnalysisService;
    }

    @PostMapping
    public ResponseEntity<CiCdAnalysisResultDto> ciAnalyze(@Valid @RequestBody AnalyzeRequest request) {
        return ResponseEntity.ok(ciCdAnalysisService.analyze(request));
    }
}
