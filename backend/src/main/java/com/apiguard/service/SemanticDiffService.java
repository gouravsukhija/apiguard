package com.apiguard.service;

import com.apiguard.dto.SemanticDiffDto;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SemanticDiffService {

    public List<SemanticDiffDto> computeDiff(String oldSpec, String newSpec) {
        OpenAPI oldApi = parse(oldSpec);
        OpenAPI newApi = parse(newSpec);

        Map<String, PathItem> oldPaths = extractPaths(oldApi);
        Map<String, PathItem> newPaths = extractPaths(newApi);

        List<SemanticDiffDto> diffs = new ArrayList<>();

        diffs.addAll(detectEndpointChanges(oldPaths, newPaths));
        diffs.addAll(detectMethodChanges(oldPaths, newPaths));
        diffs.addAll(detectOperationChanges(oldPaths, newPaths));

        return diffs;
    }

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

    private Map<String, PathItem> extractPaths(OpenAPI api) {
        if (api.getPaths() == null) {
            return Map.of();
        }
        return api.getPaths();
    }

    // --- Endpoint-level diff ---

    private List<SemanticDiffDto> detectEndpointChanges(
            Map<String, PathItem> oldPaths,
            Map<String, PathItem> newPaths) {

        List<SemanticDiffDto> diffs = new ArrayList<>();

        for (String path : newPaths.keySet()) {
            if (!oldPaths.containsKey(path)) {
                diffs.add(build("ENDPOINT_ADDED", "PATH", path, null,
                        "Endpoint added: " + path));
            }
        }

        for (String path : oldPaths.keySet()) {
            if (!newPaths.containsKey(path)) {
                diffs.add(build("ENDPOINT_REMOVED", "PATH", path, null,
                        "Endpoint removed: " + path));
            }
        }

        return diffs;
    }

    // --- Method-level diff ---

    private List<SemanticDiffDto> detectMethodChanges(
            Map<String, PathItem> oldPaths,
            Map<String, PathItem> newPaths) {

        List<SemanticDiffDto> diffs = new ArrayList<>();
        Set<String> commonPaths = intersection(oldPaths.keySet(), newPaths.keySet());

        for (String path : commonPaths) {
            Map<String, Operation> oldOps = extractOperations(oldPaths.get(path));
            Map<String, Operation> newOps = extractOperations(newPaths.get(path));

            for (String method : newOps.keySet()) {
                if (!oldOps.containsKey(method)) {
                    diffs.add(build("METHOD_ADDED", "PATH", path, method,
                            "HTTP method added: " + method.toUpperCase() + " " + path));
                }
            }

            for (String method : oldOps.keySet()) {
                if (!newOps.containsKey(method)) {
                    diffs.add(build("METHOD_REMOVED", "PATH", path, method,
                            "HTTP method removed: " + method.toUpperCase() + " " + path));
                }
            }
        }

        return diffs;
    }

    // --- Changes within existing operations ---

    private List<SemanticDiffDto> detectOperationChanges(
            Map<String, PathItem> oldPaths,
            Map<String, PathItem> newPaths) {

        List<SemanticDiffDto> diffs = new ArrayList<>();
        Set<String> commonPaths = intersection(oldPaths.keySet(), newPaths.keySet());

        for (String path : commonPaths) {
            Map<String, Operation> oldOps = extractOperations(oldPaths.get(path));
            Map<String, Operation> newOps = extractOperations(newPaths.get(path));
            Set<String> commonMethods = intersection(oldOps.keySet(), newOps.keySet());

            for (String method : commonMethods) {
                Map<String, Parameter> oldParams = extractParameters(oldPaths.get(path), oldOps.get(method));
                Map<String, Parameter> newParams = extractParameters(newPaths.get(path), newOps.get(method));

                for (String paramKey : newParams.keySet()) {
                    if (!oldParams.containsKey(paramKey)) {
                        Parameter parameter = newParams.get(paramKey);
                        boolean required = Boolean.TRUE.equals(parameter.getRequired());
                        SemanticDiffDto added = build("PARAMETER_ADDED", "PARAMETER", path, method,
                                (required ? "Required parameter added: " : "Parameter added: ")
                                        + paramKey + " on " + method.toUpperCase() + " " + path);
                        added.setNewRequired(required);
                        diffs.add(added);
                    }
                }

                for (String paramKey : oldParams.keySet()) {
                    if (!newParams.containsKey(paramKey)) {
                        String paramName = oldParams.get(paramKey).getName();
                        diffs.add(build("PARAMETER_REMOVED", "PARAMETER", path, method,
                                "Parameter removed: '" + paramName + "' on " + method.toUpperCase() + " " + path));
                    }
                }

                Operation before = oldOps.get(method);
                Operation after = newOps.get(method);
                if (before.getResponses() != null) {
                    for (String code : before.getResponses().keySet()) {
                        if (after.getResponses() == null || !after.getResponses().containsKey(code)) {
                            diffs.add(build("RESPONSE_REMOVED", "RESPONSE", path, method,
                                    "Response " + code + " removed from " + method.toUpperCase() + " " + path));
                        }
                    }
                }
                if (after.getRequestBody() != null && Boolean.TRUE.equals(after.getRequestBody().getRequired())
                        && (before.getRequestBody() == null || !Boolean.TRUE.equals(before.getRequestBody().getRequired()))) {
                    diffs.add(build("REQUEST_BODY_REQUIRED_CHANGED", "REQUEST_BODY", path, method,
                            "Request body became required on " + method.toUpperCase() + " " + path));
                }
                diffs.addAll(detectParameterFlagChanges(oldParams, newParams, path, method));
            }
        }

        return diffs;
    }

    private List<SemanticDiffDto> detectParameterFlagChanges(
            Map<String, Parameter> oldParams,
            Map<String, Parameter> newParams,
            String path,
            String method) {

        List<SemanticDiffDto> diffs = new ArrayList<>();
        Set<String> commonKeys = intersection(oldParams.keySet(), newParams.keySet());

        for (String paramKey : commonKeys) {
            Parameter oldParam = oldParams.get(paramKey);
            Parameter newParam = newParams.get(paramKey);
            String paramName = oldParam.getName();
            String methodUpper = method.toUpperCase();

            boolean oldRequired = Boolean.TRUE.equals(oldParam.getRequired());
            boolean newRequired = Boolean.TRUE.equals(newParam.getRequired());

            if (oldRequired != newRequired) {
                String from = oldRequired ? "required" : "optional";
                String to   = newRequired ? "required" : "optional";
                SemanticDiffDto changed = build("PARAMETER_REQUIRED_CHANGED", "PARAMETER", path, method,
                        "Parameter '" + paramName + "' changed from " + from + " to " + to
                                + " on " + methodUpper + " " + path);
                changed.setNewRequired(newRequired);
                diffs.add(changed);
            }

            String oldType = extractSchemaType(oldParam);
            String newType = extractSchemaType(newParam);

            if (oldType != null && newType != null && !oldType.equals(newType)) {
                diffs.add(build("PARAMETER_TYPE_CHANGED", "PARAMETER", path, method,
                        "Parameter '" + paramName + "' type changed from " + oldType
                                + " to " + newType + " on " + methodUpper + " " + path));
            }

            List<Object> oldEnum = oldParam.getSchema() != null ? oldParam.getSchema().getEnum() : null;
            List<Object> newEnum = newParam.getSchema() != null ? newParam.getSchema().getEnum() : null;

            if (oldEnum != null && newEnum != null) {
                for (Object val : oldEnum) {
                    if (!newEnum.contains(val)) {
                        diffs.add(build("PARAMETER_ENUM_VALUE_REMOVED", "PARAMETER", path, method,
                                "Parameter '" + paramName + "' enum value '" + val
                                        + "' removed on " + methodUpper + " " + path));
                    }
                }
            }
        }

        return diffs;
    }

    // --- Helpers ---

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

    private Map<String, Parameter> extractParameters(PathItem item, Operation operation) {
        Map<String, Parameter> params = new LinkedHashMap<>();
        addParameters(params, item.getParameters());
        addParameters(params, operation.getParameters()); // operation overrides path defaults
        return params;
    }

    private void addParameters(Map<String, Parameter> params, List<Parameter> parameters) {
        if (parameters == null) return;
        for (Parameter p : parameters) {
            if (p.getName() != null && p.getIn() != null) {
                params.put(p.getIn() + ":" + p.getName(), p);
            }
        }
    }

    private String extractSchemaType(Parameter parameter) {
        if (parameter.getSchema() == null) {
            return null;
        }
        return parameter.getSchema().getType(); // may be null for $ref or composed schemas
    }

    private Set<String> intersection(Set<String> a, Set<String> b) {
        return a.stream()
                .filter(b::contains)
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    private SemanticDiffDto build(String type, String entityType, String path, String method, String description) {
        SemanticDiffDto dto = new SemanticDiffDto();
        dto.setType(type);
        dto.setEntityType(entityType);
        dto.setPath(path);
        dto.setMethod(method);
        dto.setDescription(description);
        return dto;
    }
}
