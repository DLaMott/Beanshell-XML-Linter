package com.beanshellxmllinter.cli;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Parses raw CLI arguments (from {@link com.beanshellxmllinter.Main}) into a {@link CliArgs}. */
public final class ArgParser {

    private ArgParser() {
    }

    /** Thrown for any usage error: an unknown flag, a flag missing its required value, or no paths given. */
    public static class ArgParseException extends RuntimeException {
        /** @param message shown on stderr above the usage text */
        public ArgParseException(String message) {
            super(message);
        }
    }

    /**
     * @param args raw CLI arguments, as passed to {@code main}
     * @return the parsed arguments
     * @throws ArgParseException on an unknown flag, a flag missing its required value, or
     *                           no path arguments given (unless {@code --help}/{@code -h} was passed)
     */
    public static CliArgs parse(String[] args) {
        List<Path> targets = new ArrayList<>();
        Set<String> disabled = new LinkedHashSet<>();
        boolean failOnWarning = false;
        boolean help = false;
        String changedSinceRef = null;

        int i = 0;
        while (i < args.length) {
            String arg = args[i];
            switch (arg) {
                case "--fail-on-warning" -> {
                    failOnWarning = true;
                    i++;
                }
                case "--disable" -> {
                    if (i + 1 >= args.length) {
                        throw new ArgParseException("--disable requires a rule id argument");
                    }
                    disabled.add(args[i + 1]);
                    i += 2;
                }
                case "--changed-since" -> {
                    if (i + 1 >= args.length) {
                        throw new ArgParseException("--changed-since requires a git ref argument");
                    }
                    changedSinceRef = args[i + 1];
                    i += 2;
                }
                case "--help", "-h" -> {
                    help = true;
                    i++;
                }
                default -> {
                    if (arg.startsWith("--")) {
                        throw new ArgParseException("Unknown flag: " + arg);
                    }
                    targets.add(Path.of(arg));
                    i++;
                }
            }
        }

        if (!help && targets.isEmpty()) {
            throw new ArgParseException("No file or directory paths given");
        }

        return new CliArgs(targets, failOnWarning, disabled, help, changedSinceRef);
    }

    /** @return the multi-line help text printed for {@code --help}/{@code -h} and on a usage error. */
    public static String usage() {
        return """
                Usage: beanshell-xml-linter [options] <path> [path...]

                Lints BeanShell source embedded in <Source> elements of SailPoint IIQ XML files.

                Arguments:
                  <path>                 One or more XML files or directories (searched recursively).

                Options:
                  --fail-on-warning      Exit non-zero if any WARNING-severity finding is present
                                         (syntax/XML errors always exit non-zero regardless of this flag).
                  --disable <ruleId>     Disable a lint rule by id. Repeatable.
                  --changed-since <ref>  Only lint *.xml files that differ from <ref> (via
                                         `git diff --name-only`, scoped to the given <path>
                                         arguments) instead of every *.xml file under <path>.
                                         Requires git on PATH and <path> to be inside a git
                                         working tree.
                  --help, -h             Show this message.
                """;
    }
}
