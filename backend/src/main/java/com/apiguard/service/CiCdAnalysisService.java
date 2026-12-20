package com.apiguard.service;

import com.apiguard.dto.AnalyzeRequest;
import com.apiguard.dto.CiCdAnalysisResultDto;

public interface CiCdAnalysisService {
    CiCdAnalysisResultDto analyze(AnalyzeRequest request);
}
