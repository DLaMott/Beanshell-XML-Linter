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
 * Flags {@code new URL(...)} whose argument isn't a single fixed string literal (CWE-918): a
 * URL built from a variable or concatenation may be steerable to an internal/unintended host if
 * that value is ever influenced by external input. A call built entirely from a hardcoded
 * literal endpoint is not flagged - only variable/concatenated construction is.
 */
public final class SsrfRiskRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("new\\s+URL\\s*\\(([^)]*)\\)");
    private static final Pattern FIXED_LITERAL_ONLY = Pattern.compile("^\\s*\"[^\"]*\"\\s*$");

    @Override
    public String id() {
        return "ssrf-risk";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String text = masked.masked();
        Matcher matcher = PATTERN.matcher(text);
        while (matcher.find()) {
            if (!FIXED_LITERAL_ONLY.matcher(matcher.group(1)).matches()) {
                int localLine = LineIndex.lineAt(text, matcher.start());
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "URL built from a variable/expression, not a fixed literal; verify it "
                                + "can't be influenced by external input (SSRF risk)"));
            }
        }
        return findings;
    }
}
