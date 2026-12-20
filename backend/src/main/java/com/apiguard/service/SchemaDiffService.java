package com.apiguard.service;

import com.apiguard.dto.SchemaDiffDto;

import java.util.List;

public interface SchemaDiffService {
    List<SchemaDiffDto> computeSchemaDiff(String oldSpec, String newSpec);
}
