package com.apiguard.service;

import com.apiguard.dto.SchemaDiffDto;

import io.swagger.v3.oas.models.OpenAPI;
import java.util.List;

public interface SchemaDiffService {
    List<SchemaDiffDto> computeSchemaDiff(OpenAPI oldApi, OpenAPI newApi);
}
