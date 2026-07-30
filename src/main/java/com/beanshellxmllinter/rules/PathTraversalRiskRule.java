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
 * Flags {@code new File(...)}/{@code Paths.get(...)} whose argument is built via string
 * concatenation rather than a fixed literal (CWE-22): a hand-built path is how "../" segments
 * from external input end up escaping the intended directory.
 */
public final class PathTraversalRiskRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile(
            "(?:new\\s+File|Paths\\s*\\.\\s*get)\\s*\\(([^)]*)\\)");

    @Override
    public String id() {
        return "path-traversal-risk";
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
            if (matcher.group(1).contains("+")) {
                int localLine = LineIndex.lineAt(text, matcher.start());
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "File path built via string concatenation; validate/normalize the result "
                                + "to prevent path traversal"));
            }
        }
        return findings;
    }
}
