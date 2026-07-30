package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.syntax.LineMapper;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.LineIndex;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flags logging calls whose argument expression contains a bare identifier named like a secret
 * (CWE-532) - e.g. {@code log.info("token=" + token)}. Matches against masked text so a log
 * message that merely *mentions* the word "password" in its static string content (inside
 * quotes) doesn't trigger this - only an actual variable reference in the expression does,
 * which is what risks logging the live sensitive value rather than just a label.
 */
public final class SensitiveDataLoggingRule implements LintRule {

    private static final Pattern LOG_CALL = Pattern.compile(
            "(?:\\blog\\s*\\.\\s*(?:info|debug|warn|error|trace)|System\\s*\\.\\s*(?:out|err)\\s*\\.\\s*println)"
                    + "\\s*\\(([^;]*)\\)\\s*;");
    private static final Pattern SENSITIVE_IDENTIFIER = Pattern.compile(
            "(?i)\\b(password|secret|api[_-]?key|token|passwd|pwd)\\b");

    @Override
    public String id() {
        return "sensitive-data-logging";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String text = masked.masked();
        Matcher logMatcher = LOG_CALL.matcher(text);
        while (logMatcher.find()) {
            String args = logMatcher.group(1);
            Matcher sensitiveMatcher = SENSITIVE_IDENTIFIER.matcher(args);
            if (sensitiveMatcher.find()) {
                int offset = logMatcher.start(1) + sensitiveMatcher.start();
                int localLine = LineIndex.lineAt(text, offset);
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "Logging call appears to include a sensitive value ('"
                                + sensitiveMatcher.group(1) + "')"));
            }
        }
        return findings;
    }
}
