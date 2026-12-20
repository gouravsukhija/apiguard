package com.apiguard.service;

import com.apiguard.dto.AnalysisSummaryDto;
import com.apiguard.dto.AnalyzeResponse;

public interface AnalysisSummaryService {
    AnalysisSummaryDto summarize(AnalyzeResponse analyzeResponse);
}
