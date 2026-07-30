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
 * Flags an apparent hardcoded credential: a variable named like a secret assigned
 * a non-trivial string literal. This is a pragmatic heuristic, not a real secret
 * scanner (dedicated tools exist for that) - it exists to catch the most obvious,
 * accidental cases in IIQ rules.
 */
public final class HardcodedSecretRule implements LintRule {

    // Matches against the *original* (unmasked) content, since the masker blanks
    // out string literal contents - which is exactly the value this rule needs
    // to inspect. Accepts the minor risk of also matching inside a comment.
    private static final Pattern PATTERN = Pattern.compile(
            "(?i)\\b(password|secret|api[_-]?key|token|passwd|pwd)\\b\\s*=\\s*\"([^\"]*)\"");

    private static final Pattern PLACEHOLDER = Pattern.compile(
            "(?i)^\\s*(|todo|fixme|xxx|changeme|change_me|<.*>|\\$\\{.*}|\\.\\.\\.)\\s*$");

    @Override
    public String id() {
        return "hardcoded-secret";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String content = block.content();
        Matcher matcher = PATTERN.matcher(content);
        while (matcher.find()) {
            String value = matcher.group(2);
            if (PLACEHOLDER.matcher(value).matches()) {
                continue;
            }
            int localLine = LineIndex.lineAt(content, matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    "Possible hardcoded credential assigned to '" + matcher.group(1) + "'"));
        }
        return findings;
    }
}
