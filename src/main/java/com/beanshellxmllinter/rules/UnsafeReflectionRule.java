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
 * Flags {@code Class.forName(...)} whose argument isn't a single fixed string literal
 * (CWE-470): loading a class by a non-constant name allows arbitrary class instantiation if
 * that value is ever influenced by external input. A call built entirely from a hardcoded
 * literal class name is not flagged - only variable/concatenated construction is.
 */
public final class UnsafeReflectionRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("Class\\s*\\.\\s*forName\\s*\\(([^)]*)\\)");
    private static final Pattern FIXED_LITERAL_ONLY = Pattern.compile("^\\s*\"[^\"]*\"\\s*$");

    @Override
    public String id() {
        return "unsafe-reflection";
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
                        "Class.forName() with a non-constant class name allows arbitrary class "
                                + "loading if that value is influenced by external input"));
            }
        }
        return findings;
    }
}
