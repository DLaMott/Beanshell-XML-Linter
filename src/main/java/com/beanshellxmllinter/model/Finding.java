package com.beanshellxmllinter.model;

/**
 * A single issue reported by the linter, from either a lint rule or the syntax checker.
 *
 * @param filePath path of the XML file the finding is in
 * @param line     1-based file line the finding applies to
 * @param severity WARNING or ERROR - see {@link Severity}
 * @param ruleId   the reporting rule's id (e.g. {@code "empty-catch-block"}), or one of the
 *                 built-in non-rule ids ({@code "bsh-syntax-error"}, {@code "bsh-lexical-error"},
 *                 {@code "bsh-internal-error"}, {@code "xml-not-well-formed"}, {@code "xml-nested-source"})
 * @param message  human-readable description shown by {@link com.beanshellxmllinter.report.ConsoleReporter}
 */
public record Finding(String filePath, int line, Severity severity, String ruleId, String message) {
}
