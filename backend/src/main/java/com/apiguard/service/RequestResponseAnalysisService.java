package com.apiguard.service;

import com.apiguard.dto.SchemaImpactDto;
import com.apiguard.dto.SchemaDiffDto;
import io.swagger.v3.oas.models.OpenAPI;

import java.util.List;

public interface RequestResponseAnalysisService {
    List<SchemaImpactDto> analyze(OpenAPI oldApi, OpenAPI newApi, List<SchemaDiffDto> schemaDiffs);
}
