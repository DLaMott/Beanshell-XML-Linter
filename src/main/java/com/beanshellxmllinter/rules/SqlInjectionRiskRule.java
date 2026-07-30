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
 * Flags string concatenation passed to {@code .executeQuery(...)}/{@code .executeUpdate(...)}/
 * {@code .execute(...)} (CWE-89): building SQL by hand with {@code +} instead of bind parameters
 * is the single most common real-world root cause behind SQL injection CVEs. Flags the shape of
 * the call, not proven attacker reachability - a call built entirely from fixed literals will
 * still match if it happens to use {@code +} for readability; that's the accepted tradeoff of
 * pattern matching without dataflow analysis, same as the rest of this rule set.
 */
public final class SqlInjectionRiskRule implements LintRule {

    private static final Pattern EXECUTE_CALL = Pattern.compile(
            "\\.\\s*(executeQuery|executeUpdate|execute)\\s*\\(([^;]*)\\)\\s*;");

    @Override
    public String id() {
        return "sql-injection-risk";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String text = masked.masked();
        Matcher matcher = EXECUTE_CALL.matcher(text);
        while (matcher.find()) {
            String args = matcher.group(2);
            if (args.contains("+")) {
                int localLine = LineIndex.lineAt(text, matcher.start());
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "SQL built via string concatenation passed to ." + matcher.group(1)
                                + "(); use a PreparedStatement with bind parameters instead"));
            }
        }
        return findings;
    }
}
