package com.apiguard.cli;

import java.util.Set;

public class CliArgs {

    private static final Set<String> VALID_OUTPUT_MODES = Set.of("summary", "markdown", "json");

    String oldPath;
    String newPath;
    String outputMode = "summary";
    String saveMarkdown;
    String saveJson;

    public static CliArgs parse(String[] rawArgs) {
        CliArgs args = new CliArgs();
        for (int i = 1; i < rawArgs.length; i++) {
            switch (rawArgs[i]) {
                case "--old" -> args.oldPath = requireValue(rawArgs, i++, "--old");
                case "--new" -> args.newPath = requireValue(rawArgs, i++, "--new");
                case "--output" -> args.outputMode = requireValue(rawArgs, i++, "--output");
                case "--save-markdown" -> args.saveMarkdown = requireValue(rawArgs, i++, "--save-markdown");
                case "--save-json" -> args.saveJson = requireValue(rawArgs, i++, "--save-json");
                default -> throw new IllegalArgumentException("Unknown argument: " + rawArgs[i]);
            }
        }
        return args;
    }

    private static String requireValue(String[] rawArgs, int flagIndex, String flag) {
        int valueIndex = flagIndex + 1;
        if (valueIndex >= rawArgs.length || rawArgs[valueIndex].startsWith("--")) {
            throw new IllegalArgumentException(flag + " requires a value");
        }
        return rawArgs[valueIndex];
    }

    public void validate() {
        if (oldPath == null || newPath == null) {
            throw new IllegalArgumentException("--old and --new are required");
        }
        if (!VALID_OUTPUT_MODES.contains(outputMode)) {
            throw new IllegalArgumentException("--output must be one of: summary, markdown, json. Got: " + outputMode);
        }
    }

    public String getOldPath() { return oldPath; }
    public String getNewPath() { return newPath; }
    public String getOutputMode() { return outputMode; }
    public String getSaveMarkdown() { return saveMarkdown; }
    public String getSaveJson() { return saveJson; }
}
