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
 * Flags {@code new Random(...)} (CWE-330): java.util.Random is not cryptographically secure, and
 * IIQ rules essentially never have a legitimate need for non-secure randomness (unlike a game or
 * simulation) - if a rule needs randomness at all, it's almost always for something like a
 * token/password/temp-value, which calls for {@code SecureRandom} instead.
 */
public final class InsecureRandomRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("new\\s+Random\\s*\\(");

    @Override
    public String id() {
        return "insecure-random";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        Matcher matcher = PATTERN.matcher(masked.masked());
        while (matcher.find()) {
            int localLine = LineIndex.lineAt(masked.masked(), matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    "java.util.Random is not cryptographically secure; use SecureRandom for "
                            + "anything security-sensitive (tokens, temp passwords, etc.)"));
        }
        return findings;
    }
}
