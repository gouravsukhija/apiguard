package com.apiguard.service;

import com.apiguard.dto.GovernanceIssueDto;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GovernanceService {

    public List<GovernanceIssueDto> analyze(String newSpec) {
        OpenAPI api = parse(newSpec);
        List<GovernanceIssueDto> issues = new ArrayList<>();

        if (api.getPaths() == null) return issues;

        for (Map.Entry<String, PathItem> pathEntry : api.getPaths().entrySet()) {
            String path = pathEntry.getKey();
            Map<String, Operation> operations = extractOperations(pathEntry.getValue());

            for (Map.Entry<String, Operation> opEntry : operations.entrySet()) {
                String method = opEntry.getKey().toUpperCase();
                Operation operation = opEntry.getValue();

                if (isBlank(operation.getDescription())) {
                    issues.add(issue("MISSING_OPERATION_DESCRIPTION", "ENDPOINT", path, method,
                            "Operation " + method + " " + path + " is missing description"));
                }

                if (isBlank(operation.getSummary())) {
                    issues.add(issue("MISSING_OPERATION_SUMMARY", "ENDPOINT", path, method,
                            "Operation " + method + " " + path + " is missing summary"));
                }

                if (operation.getParameters() != null) {
                    for (Parameter param : operation.getParameters()) {
                        if (isBlank(param.getDescription())) {
                            issues.add(issue("MISSING_PARAMETER_DESCRIPTION", "PARAMETER", path, method,
                                    "Parameter '" + param.getName() + "' on " + method + " " + path + " is missing description"));
                        }
                    }
                }
            }
        }

        return issues;
    }

    private OpenAPI parse(String spec) {
        ParseOptions options = new ParseOptions();
        options.setResolve(false);
        return new OpenAPIV3Parser().readContents(spec, null, options).getOpenAPI();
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private GovernanceIssueDto issue(String ruleId, String entityType, String path, String method, String message) {
        GovernanceIssueDto dto = new GovernanceIssueDto();
        dto.setRuleId(ruleId);
        dto.setEntityType(entityType);
        dto.setPath(path);
        dto.setMethod(method);
        dto.setMessage(message);
        return dto;
    }
}
