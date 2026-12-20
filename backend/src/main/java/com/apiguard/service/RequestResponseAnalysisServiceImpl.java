package com.apiguard.service;

import com.apiguard.dto.ImpactedOperationDto;
import com.apiguard.dto.SchemaImpactDto;
import com.apiguard.dto.SchemaDiffDto;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

@Service
public class RequestResponseAnalysisServiceImpl implements RequestResponseAnalysisService {

    @Override
    public List<SchemaImpactDto> analyze(OpenAPI oldApi, OpenAPI newApi, List<SchemaDiffDto> schemaDiffs) {
        if (schemaDiffs.isEmpty()) return Collections.emptyList();

        boolean hasRemoval = schemaDiffs.stream().anyMatch(d -> "SCHEMA_REMOVED".equals(d.getChangeType()));
        var oldReverse = hasRemoval ? buildReverseDependencyGraph(buildSchemaDependencyGraph(oldApi)) : null;
        var oldRequests = hasRemoval ? findRequestBodySchemaUsages(oldApi) : null;
        var oldResponses = hasRemoval ? findResponseSchemaUsages(oldApi) : null;

        Map<String, Set<String>> forwardDeps = buildSchemaDependencyGraph(newApi);
        Map<String, Set<String>> reverseDeps = buildReverseDependencyGraph(forwardDeps);

        Map<String, List<ImpactedOperationDto>> requestUsages = findRequestBodySchemaUsages(newApi);
        Map<String, List<ImpactedOperationDto>> responseUsages = findResponseSchemaUsages(newApi);

        List<SchemaImpactDto> impacts = new ArrayList<>();
        for (SchemaDiffDto diff : schemaDiffs) {
            List<ImpactedOperationDto> ops = "SCHEMA_REMOVED".equals(diff.getChangeType())
                    ? resolveImpactedOperations(diff.getSchemaName(), oldReverse, oldRequests, oldResponses)
                    : resolveImpactedOperations(diff.getSchemaName(), reverseDeps, requestUsages, responseUsages);

            SchemaImpactDto impact = new SchemaImpactDto();
            impact.setSchemaName(diff.getSchemaName());
            impact.setPropertyPath(diff.getPropertyPath());
            impact.setChangeType(diff.getChangeType());
            impact.setDescription(diff.getDescription());
            impact.setNewRequired(diff.getNewRequired());
            impact.setImpactedOperations(ops);
            impacts.add(impact);
        }

        return impacts;
    }

    // --- Schema dependency graph ---

    @SuppressWarnings({"unchecked", "rawtypes"})
    Map<String, Set<String>> buildSchemaDependencyGraph(OpenAPI api) {
        Map<String, Set<String>> graph = new LinkedHashMap<>();
        if (api.getComponents() == null || api.getComponents().getSchemas() == null) {
            return graph;
        }
        Map<String, Schema> schemas = (Map<String, Schema>) (Map) api.getComponents().getSchemas();
        for (Map.Entry<String, Schema> entry : schemas.entrySet()) {
            Set<String> deps = new LinkedHashSet<>();
            collectSchemaDependencies(entry.getValue(), deps);
            graph.put(entry.getKey(), deps);
        }
        return graph;
    }

    @SuppressWarnings("rawtypes")
    private void collectSchemaDependencies(Schema<?> schema, Set<String> deps) {
        if (schema == null) return;

        String ref = schema.get$ref();
        if (ref != null) {
            String name = extractSchemaNameFromRef(ref);
            if (name != null) deps.add(name);
            return;
        }

        Map<String, Schema> props = schema.getProperties();
        if (props != null) {
            for (Schema propSchema : props.values()) {
                collectSchemaDependencies(propSchema, deps);
            }
        }

        if (schema.getItems() != null) {
            collectSchemaDependencies(schema.getItems(), deps);
        }

        List<Schema> allOf = schema.getAllOf();
        if (allOf != null) for (Schema s : allOf) collectSchemaDependencies(s, deps);

        List<Schema> anyOf = schema.getAnyOf();
        if (anyOf != null) for (Schema s : anyOf) collectSchemaDependencies(s, deps);

        List<Schema> oneOf = schema.getOneOf();
        if (oneOf != null) for (Schema s : oneOf) collectSchemaDependencies(s, deps);
    }

    private Map<String, Set<String>> buildReverseDependencyGraph(Map<String, Set<String>> forwardDeps) {
        Map<String, Set<String>> reverse = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : forwardDeps.entrySet()) {
            for (String dep : entry.getValue()) {
                reverse.computeIfAbsent(dep, k -> new LinkedHashSet<>()).add(entry.getKey());
            }
        }
        return reverse;
    }

    // --- Operation usage maps ---

    Map<String, List<ImpactedOperationDto>> findRequestBodySchemaUsages(OpenAPI api) {
        Map<String, List<ImpactedOperationDto>> usages = new LinkedHashMap<>();
        if (api.getPaths() == null) return usages;

        for (Map.Entry<String, PathItem> pathEntry : api.getPaths().entrySet()) {
            String path = pathEntry.getKey();
            for (Map.Entry<String, Operation> opEntry : extractOperations(pathEntry.getValue()).entrySet()) {
                String method = opEntry.getKey().toUpperCase();
                Operation op = opEntry.getValue();

                if (op.getRequestBody() == null || op.getRequestBody().getContent() == null) continue;

                for (Map.Entry<String, MediaType> mediaEntry : op.getRequestBody().getContent().entrySet()) {
                    for (String schemaName : resolveSchemaNames(mediaEntry.getValue().getSchema())) {
                        usages.computeIfAbsent(schemaName, k -> new ArrayList<>())
                              .add(impactedOp(path, method, "REQUEST_BODY", mediaEntry.getKey()));
                    }
                }
            }
        }
        return usages;
    }

    Map<String, List<ImpactedOperationDto>> findResponseSchemaUsages(OpenAPI api) {
        Map<String, List<ImpactedOperationDto>> usages = new LinkedHashMap<>();
        if (api.getPaths() == null) return usages;

        for (Map.Entry<String, PathItem> pathEntry : api.getPaths().entrySet()) {
            String path = pathEntry.getKey();
            for (Map.Entry<String, Operation> opEntry : extractOperations(pathEntry.getValue()).entrySet()) {
                String method = opEntry.getKey().toUpperCase();
                Operation op = opEntry.getValue();

                if (op.getResponses() == null) continue;

                for (ApiResponse response : op.getResponses().values()) {
                    if (response == null || response.getContent() == null) continue;

                    for (Map.Entry<String, MediaType> mediaEntry : response.getContent().entrySet()) {
                        for (String schemaName : resolveSchemaNames(mediaEntry.getValue().getSchema())) {
                            usages.computeIfAbsent(schemaName, k -> new ArrayList<>())
                                  .add(impactedOp(path, method, "RESPONSE_BODY", mediaEntry.getKey()));
                        }
                    }
                }
            }
        }
        return usages;
    }

    // --- Impact resolution ---

    List<ImpactedOperationDto> resolveImpactedOperations(
            String schemaName,
            Map<String, Set<String>> reverseDeps,
            Map<String, List<ImpactedOperationDto>> requestUsages,
            Map<String, List<ImpactedOperationDto>> responseUsages) {

        Set<String> affectedSchemas = findAllDependents(schemaName, reverseDeps);
        Set<String> seen = new LinkedHashSet<>();
        List<ImpactedOperationDto> result = new ArrayList<>();

        for (String schema : affectedSchemas) {
            for (ImpactedOperationDto op : requestUsages.getOrDefault(schema, Collections.emptyList())) {
                if (seen.add(dedupeKey(op))) result.add(op);
            }
            for (ImpactedOperationDto op : responseUsages.getOrDefault(schema, Collections.emptyList())) {
                if (seen.add(dedupeKey(op))) result.add(op);
            }
        }

        return result;
    }

    private Set<String> findAllDependents(String schemaName, Map<String, Set<String>> reverseDeps) {
        Set<String> visited = new LinkedHashSet<>();
        visited.add(schemaName);
        Queue<String> queue = new LinkedList<>(reverseDeps.getOrDefault(schemaName, Collections.emptySet()));
        while (!queue.isEmpty()) {
            String next = queue.poll();
            if (visited.add(next)) {
                queue.addAll(reverseDeps.getOrDefault(next, Collections.emptySet()));
            }
        }
        return visited;
    }

    // --- Helpers ---

    String extractTopLevelSchemaName(String propertyPath) {
        if (propertyPath == null) return null;
        int dot = propertyPath.indexOf('.');
        return dot >= 0 ? propertyPath.substring(0, dot) : propertyPath;
    }

    @SuppressWarnings("rawtypes")
    private Set<String> resolveSchemaNames(Schema<?> schema) {
        Set<String> names = new LinkedHashSet<>();
        if (schema == null) return names;

        if (schema.get$ref() != null) {
            String name = extractSchemaNameFromRef(schema.get$ref());
            if (name != null) names.add(name);
            return names;
        }

        if ("array".equals(schema.getType()) && schema.getItems() != null) {
            names.addAll(resolveSchemaNames(schema.getItems()));
            return names;
        }

        if (schema.getProperties() != null) {
            for (Object child : schema.getProperties().values()) names.addAll(resolveSchemaNames((Schema) child));
        }
        List<Schema> allOf = schema.getAllOf();
        if (allOf != null) for (Schema s : allOf) names.addAll(resolveSchemaNames(s));

        List<Schema> anyOf = schema.getAnyOf();
        if (anyOf != null) for (Schema s : anyOf) names.addAll(resolveSchemaNames(s));

        List<Schema> oneOf = schema.getOneOf();
        if (oneOf != null) for (Schema s : oneOf) names.addAll(resolveSchemaNames(s));

        return names;
    }

    private String extractSchemaNameFromRef(String ref) {
        if (ref == null) return null;
        String prefix = "#/components/schemas/";
        if (!ref.startsWith(prefix)) return null;
        String name = ref.substring(prefix.length());
        return name.contains("/") ? null : name.replace("~1", "/").replace("~0", "~");
    }

    private Map<String, Operation> extractOperations(PathItem pathItem) {
        Map<String, Operation> ops = new LinkedHashMap<>();
        if (pathItem.getGet()     != null) ops.put("get",     pathItem.getGet());
        if (pathItem.getPost()    != null) ops.put("post",    pathItem.getPost());
        if (pathItem.getPut()     != null) ops.put("put",     pathItem.getPut());
        if (pathItem.getPatch()   != null) ops.put("patch",   pathItem.getPatch());
        if (pathItem.getDelete()  != null) ops.put("delete",  pathItem.getDelete());
        if (pathItem.getHead()    != null) ops.put("head",    pathItem.getHead());
        if (pathItem.getOptions() != null) ops.put("options", pathItem.getOptions());
        if (pathItem.getTrace()   != null) ops.put("trace",   pathItem.getTrace());
        return ops;
    }

    private ImpactedOperationDto impactedOp(String path, String method, String usageType, String mediaType) {
        ImpactedOperationDto dto = new ImpactedOperationDto();
        dto.setPath(path);
        dto.setMethod(method);
        dto.setUsageType(usageType);
        dto.setMediaType(mediaType);
        return dto;
    }

    private String dedupeKey(ImpactedOperationDto op) {
        return op.getPath() + ":" + op.getMethod() + ":" + op.getUsageType() + ":" + op.getMediaType();
    }
}
