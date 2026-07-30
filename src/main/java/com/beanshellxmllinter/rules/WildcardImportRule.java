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
 * Flags wildcard imports (Google Java Style Guide 3.3.1 bans both regular and static wildcard
 * imports): they pollute the namespace and make it unclear which package a symbol used in the
 * rule body actually came from during review.
 */
public final class WildcardImportRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("import\\s+(?:static\\s+)?[\\w.]+\\.\\*\\s*;");

    @Override
    public String id() {
        return "wildcard-import";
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
            int localLine = LineIndex.lineAt(text, matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    "Wildcard import '" + matcher.group().trim() + "' - list needed types explicitly"));
        }
        return findings;
    }
}
