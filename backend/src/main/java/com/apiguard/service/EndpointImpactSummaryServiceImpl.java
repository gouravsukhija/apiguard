package com.apiguard.service;

import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.EndpointImpactDto;
import com.apiguard.dto.GovernanceIssueDto;
import com.apiguard.dto.ImpactedOperationDto;
import com.apiguard.dto.SchemaImpactDetailDto;
import com.apiguard.dto.SchemaImpactDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EndpointImpactSummaryServiceImpl implements EndpointImpactSummaryService {

    @Override
    public List<EndpointImpactDto> summarize(
            List<SchemaImpactDto> schemaImpacts,
            List<BreakingChangeDto> breakingChanges,
            List<GovernanceIssueDto> governanceIssues) {

        Map<String, EndpointImpactDto> summaryMap = new LinkedHashMap<>();
        Map<String, Set<String>> requestImpactSeen  = new LinkedHashMap<>();
        Map<String, Set<String>> responseImpactSeen = new LinkedHashMap<>();
        Map<String, Set<String>> breakingChangesSeen = new LinkedHashMap<>();
        Map<String, Set<String>> governanceIssuesSeen = new LinkedHashMap<>();

        for (SchemaImpactDto impact : schemaImpacts) {
            if (impact.getImpactedOperations() == null) continue;
            for (ImpactedOperationDto op : impact.getImpactedOperations()) {
                addSchemaImpactToEndpoint(impact, op, summaryMap, requestImpactSeen, responseImpactSeen);
            }
        }

        for (BreakingChangeDto bc : breakingChanges) {
            addBreakingChangeToEndpoint(bc, summaryMap, breakingChangesSeen);
        }

        for (GovernanceIssueDto gi : governanceIssues) {
            addGovernanceIssueToEndpoint(gi, summaryMap, governanceIssuesSeen);
        }

        for (EndpointImpactDto dto : summaryMap.values()) {
            dto.setRiskLevel(computeEndpointRisk(dto));
            sortImpacts(dto.getRequestImpacts());
            sortImpacts(dto.getResponseImpacts());
        }

        List<EndpointImpactDto> result = new ArrayList<>(summaryMap.values());
        result.sort(Comparator.comparing(EndpointImpactDto::getPath)
                .thenComparing(EndpointImpactDto::getMethod));
        return result;
    }

    private void addSchemaImpactToEndpoint(
            SchemaImpactDto impact,
            ImpactedOperationDto op,
            Map<String, EndpointImpactDto> summaryMap,
            Map<String, Set<String>> requestImpactSeen,
            Map<String, Set<String>> responseImpactSeen) {

        String key = endpointKey(op.getPath(), op.getMethod());
        EndpointImpactDto dto = getOrCreateEndpointSummary(key, op.getPath(), op.getMethod(), summaryMap);
        String detailKey = detailDedupeKey(impact);

        if ("REQUEST_BODY".equals(op.getUsageType())) {
            if (requestImpactSeen.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(detailKey)) {
                dto.getRequestImpacts().add(toDetail(impact, op.getUsageType()));
            }
        } else if ("RESPONSE_BODY".equals(op.getUsageType())) {
            if (responseImpactSeen.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(detailKey)) {
                dto.getResponseImpacts().add(toDetail(impact, op.getUsageType()));
            }
        }
    }

    private void addBreakingChangeToEndpoint(
            BreakingChangeDto bc,
            Map<String, EndpointImpactDto> summaryMap,
            Map<String, Set<String>> seen) {

        if (bc.getPath() == null || bc.getMethod() == null) return;
        String method = bc.getMethod().toUpperCase();
        String key = endpointKey(bc.getPath(), method);
        EndpointImpactDto dto = getOrCreateEndpointSummary(key, bc.getPath(), method, summaryMap);

        String dedupeKey = bc.getType() + ":" + bc.getDescription();
        if (seen.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(dedupeKey)) {
            dto.getBreakingChanges().add(bc);
        }
    }

    private void addGovernanceIssueToEndpoint(
            GovernanceIssueDto gi,
            Map<String, EndpointImpactDto> summaryMap,
            Map<String, Set<String>> seen) {

        if (gi.getPath() == null || gi.getMethod() == null) return;
        String method = gi.getMethod().toUpperCase();
        String key = endpointKey(gi.getPath(), method);
        EndpointImpactDto dto = getOrCreateEndpointSummary(key, gi.getPath(), method, summaryMap);

        String dedupeKey = gi.getRuleId() + ":" + gi.getMessage();
        if (seen.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(dedupeKey)) {
            dto.getGovernanceIssues().add(gi);
        }
    }

    private EndpointImpactDto getOrCreateEndpointSummary(
            String key, String path, String method,
            Map<String, EndpointImpactDto> summaryMap) {

        return summaryMap.computeIfAbsent(key, k -> {
            EndpointImpactDto dto = new EndpointImpactDto();
            dto.setPath(path);
            dto.setMethod(method);
            dto.setRequestImpacts(new ArrayList<>());
            dto.setResponseImpacts(new ArrayList<>());
            dto.setBreakingChanges(new ArrayList<>());
            dto.setGovernanceIssues(new ArrayList<>());
            return dto;
        });
    }

    private String computeEndpointRisk(EndpointImpactDto dto) {
        if (!dto.getBreakingChanges().isEmpty()) return "HIGH";
        for (SchemaImpactDetailDto d : dto.getRequestImpacts()) {
            if (d.isBreaking()) return "HIGH";
        }
        for (SchemaImpactDetailDto d : dto.getResponseImpacts()) {
            if (d.isBreaking()) return "HIGH";
        }
        return "LOW";
    }

    private void sortImpacts(List<SchemaImpactDetailDto> impacts) {
        impacts.sort(Comparator.comparing(
                SchemaImpactDetailDto::getPropertyPath,
                Comparator.nullsLast(Comparator.naturalOrder())));
    }

    private SchemaImpactDetailDto toDetail(SchemaImpactDto impact, String usage) {
        var detail = new SchemaImpactDetailDto(
                impact.getSchemaName(),
                impact.getPropertyPath(),
                impact.getChangeType(),
                impact.getDescription()
        );
        detail.setBreaking(BreakingChangeService.breaksSchema(impact.getChangeType(), impact.getNewRequired(), usage));
        return detail;
    }

    private String endpointKey(String path, String method) {
        return path + ":" + method;
    }

    private String detailDedupeKey(SchemaImpactDto impact) {
        return impact.getSchemaName() + ":" + impact.getPropertyPath() + ":" + impact.getChangeType() + ":" + impact.getDescription();
    }
}
