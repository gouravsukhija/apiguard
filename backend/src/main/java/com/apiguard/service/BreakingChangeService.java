package com.apiguard.service;

import com.apiguard.dto.BreakingChangeDto;
import com.apiguard.dto.SemanticDiffDto;
import com.apiguard.dto.SchemaImpactDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BreakingChangeService {

    public List<BreakingChangeDto> classify(List<SemanticDiffDto> diffs) {
        List<BreakingChangeDto> result = new ArrayList<>();
        for (SemanticDiffDto diff : diffs) {
            BreakingChangeDto breaking = toBreakingChange(diff);
            if (breaking != null) {
                result.add(breaking);
            }
        }
        return result;
    }

    public List<BreakingChangeDto> classify(List<SemanticDiffDto> diffs, List<SchemaImpactDto> impacts) {
        List<BreakingChangeDto> result = new ArrayList<>(classify(diffs));
        for (SchemaImpactDto diff : impacts) {
            var operations = diff.getImpactedOperations();
            boolean breaking = operations.isEmpty()
                    ? breaksSchema(diff.getChangeType(), diff.getNewRequired(), "REQUEST_BODY")
                    : operations.stream().anyMatch(op ->
                            breaksSchema(diff.getChangeType(), diff.getNewRequired(), op.getUsageType()));
            if (breaking) {
                result.add(buildSchema(diff));
            }
        }
        return result;
    }

    private BreakingChangeDto toBreakingChange(SemanticDiffDto diff) {
        return switch (diff.getType()) {
            case "ENDPOINT_REMOVED"              -> build(diff);
            case "METHOD_REMOVED"                -> build(diff);
            case "PARAMETER_REMOVED"             -> build(diff);
            case "PARAMETER_ADDED", "PARAMETER_REQUIRED_CHANGED" ->
                    Boolean.TRUE.equals(diff.getNewRequired()) ? build(diff) : null;
            case "RESPONSE_REMOVED", "REQUEST_BODY_REQUIRED_CHANGED" -> build(diff);
            case "PARAMETER_TYPE_CHANGED"        -> build(diff);
            case "PARAMETER_ENUM_VALUE_REMOVED"  -> build(diff);
            default                              -> null;
        };
    }

    static boolean breaksSchema(String type, Boolean required, String usage) {
        boolean request = "REQUEST_BODY".equals(usage);
        return switch (type) {
            case "SCHEMA_REMOVED", "FIELD_REMOVED", "OBJECT_PROPERTY_REMOVED", "FIELD_TYPE_CHANGED",
                    "ARRAY_ITEM_TYPE_CHANGED", "ENUM_VALUE_REMOVED" -> true;
            case "FIELD_ADDED", "OBJECT_PROPERTY_ADDED" -> request && Boolean.TRUE.equals(required);
            case "FIELD_REQUIRED_CHANGED" -> Boolean.valueOf(request).equals(required);
            default -> false;
        };
    }

    private BreakingChangeDto build(SemanticDiffDto diff) {
        return new BreakingChangeDto(
                diff.getType(),
                diff.getEntityType(),
                diff.getPath(),
                diff.getMethod(),
                diff.getDescription()
        );
    }

    private BreakingChangeDto buildSchema(SchemaImpactDto diff) {
        return new BreakingChangeDto(
                diff.getChangeType(),
                "SCHEMA",
                diff.getSchemaName(),
                null,
                diff.getDescription()
        );
    }
}
