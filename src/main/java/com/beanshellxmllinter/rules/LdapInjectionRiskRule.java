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
 * Flags an LDAP filter/DN fragment (a string literal containing a {@code cn=}/{@code ou=}/
 * {@code dc=}/{@code uid=} RDN marker) immediately concatenated with {@code +} (CWE-90) - the
 * exact shape real IIQ rules build DNs with, e.g. {@code "uid=" + acctId + ",cn=users,..."}.
 * Matches against the *original* (unmasked) content since the RDN markers live inside the
 * string literal - same tradeoff as {@link HardcodedSecretRule}.
 */
public final class LdapInjectionRiskRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile(
            "(?i)\"[^\"]*\\b(cn|ou|dc|uid)=[^\"]*\"\\s*\\+");

    @Override
    public String id() {
        return "ldap-injection-risk";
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
            int localLine = LineIndex.lineAt(content, matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    "Possible LDAP filter/DN built via string concatenation; escape input or use "
                            + "a parameterized filter API instead"));
        }
        return findings;
    }
}
