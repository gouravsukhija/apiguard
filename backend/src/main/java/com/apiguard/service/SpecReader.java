package com.apiguard.service;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.events.*;
import org.yaml.snakeyaml.nodes.*;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

public final class SpecReader {
    public static final int MAX_BYTES = 2 * 1024 * 1024;
    private SpecReader() {}

    public static OpenAPI parse(String text) {
        if (text == null || text.isBlank() || text.length() > MAX_BYTES
                || text.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new IllegalArgumentException("Supply a nonempty specification up to 2 MiB.");
        }
        try {
            // Inspect events before building any object graph. Never construct Java objects from YAML tags.
            LoaderOptions limits = new LoaderOptions();
            limits.setCodePointLimit(MAX_BYTES);
            limits.setNestingDepthLimit(64);
            limits.setMaxAliasesForCollections(0);
            Yaml yaml = new Yaml(limits);
            int depth = 0;
            int events = 0;
            for (Event e : yaml.parse(new StringReader(text))) {
                if (++events > 100_000 || e instanceof AliasEvent
                        || e instanceof NodeEvent n && n.getAnchor() != null
                        || e instanceof ScalarEvent scalar && scalar.getTag() != null
                        || e instanceof CollectionStartEvent collection && collection.getTag() != null) {
                    throw new IllegalArgumentException();
                }
                if (e instanceof CollectionStartEvent && ++depth > 64) throw new IllegalArgumentException();
                if (e instanceof CollectionEndEvent) depth--;
            }
            Node document = yaml.compose(new StringReader(text));
            if (!(document instanceof MappingNode)) throw new IllegalArgumentException();
            validate(document);

            ParseOptions options = new ParseOptions();
            options.setResolve(false);
            options.setResolveFully(false);
            var result = new OpenAPIV3Parser().readContents(text, null, options);
            OpenAPI api = result.getOpenAPI();
            if (api == null || api.getOpenapi() == null || !api.getOpenapi().matches("3\\.0\\.\\d+")
                    || api.getInfo() == null || api.getInfo().getTitle() == null || api.getInfo().getTitle().isBlank()
                    || api.getInfo().getVersion() == null || api.getInfo().getVersion().isBlank()
                    || api.getPaths() == null) throw new IllegalArgumentException();
            return api;
        } catch (RuntimeException ignored) {
            throw new IllegalArgumentException("Invalid or unsupported OpenAPI 3.0 document. Check info, paths, local references and input limits.");
        }
    }

    private static void validate(Node node) {
        if (node instanceof SequenceNode sequence) {
            sequence.getValue().forEach(SpecReader::validate);
        } else if (node instanceof MappingNode map) {
            var keys = new HashSet<String>();
            for (var entry : map.getValue()) {
                if (!(entry.getKeyNode() instanceof ScalarNode key) || !keys.add(key.getValue())) {
                    throw new IllegalArgumentException();
                }
                Node value = entry.getValueNode();
                if ("$ref".equals(key.getValue()) && (!(value instanceof ScalarNode ref)
                        || !ref.getValue().startsWith("#/components/"))) throw new IllegalArgumentException();
                validate(value);
            }
        }
    }
}
