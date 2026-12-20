package com.apiguard.service;

import com.apiguard.dto.SchemaDiffDto;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SchemaDiffServiceImpl implements SchemaDiffService {

    @Override
    public List<SchemaDiffDto> computeSchemaDiff(String oldSpec, String newSpec) {
        OpenAPI oldApi = parse(oldSpec);
        OpenAPI newApi = parse(newSpec);

        Map<String, Schema> oldSchemas = extractSchemas(oldApi);
        Map<String, Schema> newSchemas = extractSchemas(newApi);

        if (oldSchemas.isEmpty() && newSchemas.isEmpty()) {
            return Collections.emptyList();
        }

        List<SchemaDiffDto> diffs = new ArrayList<>();

        for (String name : oldSchemas.keySet()) {
            if (!newSchemas.containsKey(name)) {
                diffs.add(build("SCHEMA_REMOVED", name, name, safeType(oldSchemas.get(name)), null,
                        "Component schema removed: " + name));
            }
        }

        for (String schemaName : intersection(oldSchemas.keySet(), newSchemas.keySet())) {
            diffs.addAll(compareSchemas(schemaName, oldSchemas.get(schemaName), newSchemas.get(schemaName)));
        }

        return diffs;
    }

    private List<SchemaDiffDto> compareSchemas(String schemaName, Schema<?> oldSchema, Schema<?> newSchema) {
        List<SchemaDiffDto> diffs = new ArrayList<>();
        diffs.addAll(compareEnums(schemaName, schemaName, oldSchema, newSchema));
        diffs.addAll(compareArrayItems(schemaName, schemaName, oldSchema, newSchema));
        diffs.addAll(compareProperties(schemaName, schemaName, oldSchema, newSchema, false));
        return diffs;
    }

    private List<SchemaDiffDto> compareProperties(
            String schemaName,
            String basePath,
            Schema<?> oldSchema,
            Schema<?> newSchema,
            boolean nested) {

        Map<String, Schema> oldProps = safeProperties(oldSchema);
        Map<String, Schema> newProps = safeProperties(newSchema);

        if (oldProps.isEmpty() && newProps.isEmpty()) {
            return Collections.emptyList();
        }

        List<SchemaDiffDto> diffs = new ArrayList<>();
        String addedType = nested ? "OBJECT_PROPERTY_ADDED" : "FIELD_ADDED";
        String removedType = nested ? "OBJECT_PROPERTY_REMOVED" : "FIELD_REMOVED";

        Set<String> required = safeRequired(newSchema);
        for (String prop : newProps.keySet()) {
            if (!oldProps.containsKey(prop)) {
                SchemaDiffDto added = build(addedType, schemaName, basePath + "." + prop,
                        null, safeType(newProps.get(prop)),
                        (required.contains(prop) ? "Required property '" : "Property '") + prop + "' added to " + basePath);
                added.setNewRequired(required.contains(prop));
                diffs.add(added);
            }
        }

        for (String prop : oldProps.keySet()) {
            if (!newProps.containsKey(prop)) {
                diffs.add(build(removedType, schemaName, basePath + "." + prop,
                        safeType(oldProps.get(prop)), null,
                        "Property '" + prop + "' removed from " + schemaName));
            }
        }

        diffs.addAll(compareRequiredFields(schemaName, basePath, oldSchema, newSchema,
                intersection(oldProps.keySet(), newProps.keySet())));

        for (String prop : intersection(oldProps.keySet(), newProps.keySet())) {
            Schema<?> oldProp = oldProps.get(prop);
            Schema<?> newProp = newProps.get(prop);
            String path = basePath + "." + prop;
            String oldType = safeType(oldProp);
            String newType = safeType(newProp);

            if (oldType != null && newType != null && !oldType.equals(newType)) {
                diffs.add(build("FIELD_TYPE_CHANGED", schemaName, path, oldType, newType,
                        "Property '" + prop + "' changed type from " + oldType + " to " + newType));
            }

            diffs.addAll(compareEnums(schemaName, path, oldProp, newProp));
            diffs.addAll(compareArrayItems(schemaName, path, oldProp, newProp));

            if ("object".equals(oldType) && "object".equals(newType)) {
                diffs.addAll(compareProperties(schemaName, path, oldProp, newProp, true));
            }
        }

        return diffs;
    }

    private List<SchemaDiffDto> compareRequiredFields(
            String schemaName,
            String basePath,
            Schema<?> oldSchema,
            Schema<?> newSchema,
            Set<String> commonProps) {

        Set<String> oldRequired = safeRequired(oldSchema);
        Set<String> newRequired = safeRequired(newSchema);
        List<SchemaDiffDto> diffs = new ArrayList<>();

        for (String prop : commonProps) {
            boolean wasRequired = oldRequired.contains(prop);
            boolean isRequired = newRequired.contains(prop);
            if (wasRequired != isRequired) {
                String fromTo = wasRequired ? "from required to optional" : "from optional to required";
                SchemaDiffDto changed = build("FIELD_REQUIRED_CHANGED", schemaName, basePath + "." + prop,
                        null, null,
                        "Property '" + prop + "' changed " + fromTo + " in " + basePath);
                changed.setNewRequired(isRequired);
                diffs.add(changed);
            }
        }

        return diffs;
    }

    private List<SchemaDiffDto> compareEnums(
            String schemaName,
            String propertyPath,
            Schema<?> oldSchema,
            Schema<?> newSchema) {

        List<String> oldEnums = safeEnums(oldSchema);
        List<String> newEnums = safeEnums(newSchema);

        if (oldEnums.isEmpty() && newEnums.isEmpty()) {
            return Collections.emptyList();
        }

        List<SchemaDiffDto> diffs = new ArrayList<>();

        for (String value : newEnums) {
            if (!oldEnums.contains(value)) {
                diffs.add(build("ENUM_VALUE_ADDED", schemaName, propertyPath, null, null,
                        "Enum value '" + value + "' added to " + propertyPath));
            }
        }

        for (String value : oldEnums) {
            if (!newEnums.contains(value)) {
                diffs.add(build("ENUM_VALUE_REMOVED", schemaName, propertyPath, null, null,
                        "Enum value '" + value + "' removed from " + propertyPath));
            }
        }

        return diffs;
    }

    private List<SchemaDiffDto> compareArrayItems(
            String schemaName,
            String propertyPath,
            Schema<?> oldSchema,
            Schema<?> newSchema) {

        if (!"array".equals(safeType(oldSchema)) || !"array".equals(safeType(newSchema))) {
            return Collections.emptyList();
        }

        Schema<?> oldItems = oldSchema.getItems();
        Schema<?> newItems = newSchema.getItems();

        if (oldItems == null || newItems == null) {
            return Collections.emptyList();
        }

        String oldItemType = safeType(oldItems);
        String newItemType = safeType(newItems);

        if (oldItemType != null && newItemType != null && !oldItemType.equals(newItemType)) {
            return List.of(build("ARRAY_ITEM_TYPE_CHANGED", schemaName, propertyPath,
                    oldItemType, newItemType,
                    "Array item type changed from " + oldItemType + " to " + newItemType
                            + " in " + propertyPath));
        }

        return Collections.emptyList();
    }

    // --- Parsing and extraction helpers ---

    private OpenAPI parse(String spec) {
        ParseOptions options = new ParseOptions();
        options.setResolve(false);
        SwaggerParseResult result = new OpenAPIV3Parser().readContents(spec, null, options);
        if (result == null || result.getOpenAPI() == null) {
            String messages = (result != null && result.getMessages() != null)
                    ? String.join("; ", result.getMessages())
                    : "no details available";
            throw new IllegalArgumentException("Failed to parse OpenAPI spec: " + messages);
        }
        return result.getOpenAPI();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Map<String, Schema> extractSchemas(OpenAPI api) {
        if (api.getComponents() == null || api.getComponents().getSchemas() == null) {
            return Map.of();
        }
        return (Map<String, Schema>) (Map) api.getComponents().getSchemas();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Map<String, Schema> safeProperties(Schema<?> schema) {
        if (schema == null || schema.getProperties() == null) {
            return Map.of();
        }
        return (Map<String, Schema>) (Map) schema.getProperties();
    }

    private Set<String> safeRequired(Schema<?> schema) {
        if (schema == null || schema.getRequired() == null) {
            return Set.of();
        }
        return new LinkedHashSet<>(schema.getRequired());
    }

    private List<String> safeEnums(Schema<?> schema) {
        if (schema == null || schema.getEnum() == null) {
            return Collections.emptyList();
        }
        return schema.getEnum().stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toList());
    }

    private String safeType(Schema<?> schema) {
        return schema == null ? null : schema.getType();
    }

    private Set<String> intersection(Set<String> a, Set<String> b) {
        return a.stream()
                .filter(b::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private SchemaDiffDto build(String changeType, String schemaName, String propertyPath,
                                String oldType, String newType, String description) {
        SchemaDiffDto dto = new SchemaDiffDto();
        dto.setChangeType(changeType);
        dto.setSchemaName(schemaName);
        dto.setPropertyPath(propertyPath);
        dto.setOldType(oldType);
        dto.setNewType(newType);
        dto.setDescription(description);
        return dto;
    }
}
