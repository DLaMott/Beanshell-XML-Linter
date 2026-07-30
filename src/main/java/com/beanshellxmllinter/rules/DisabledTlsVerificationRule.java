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
 * Flags well-known ways to disable TLS certificate/hostname verification in Java (CWE-295):
 * an empty {@code checkServerTrusted}/{@code checkClientTrusted} body (a permissive
 * {@code X509TrustManager} that accepts any certificate chain), or the built-in
 * {@code ALLOW_ALL_HOSTNAME_VERIFIER} constant.
 */
public final class DisabledTlsVerificationRule implements LintRule {

    private static final Pattern EMPTY_TRUST_CHECK = Pattern.compile(
            "(checkServerTrusted|checkClientTrusted)\\s*\\([^)]*\\)[^{]*\\{\\s*\\}");
    private static final Pattern ALLOW_ALL_HOSTNAME = Pattern.compile("ALLOW_ALL_HOSTNAME_VERIFIER");

    @Override
    public String id() {
        return "disabled-tls-verification";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String text = masked.masked();

        Matcher trustMatcher = EMPTY_TRUST_CHECK.matcher(text);
        while (trustMatcher.find()) {
            findings.add(finding(block, text, trustMatcher.start(),
                    trustMatcher.group(1) + "(...) has an empty body, which accepts any "
                            + "certificate chain without validation"));
        }

        Matcher hostnameMatcher = ALLOW_ALL_HOSTNAME.matcher(text);
        while (hostnameMatcher.find()) {
            findings.add(finding(block, text, hostnameMatcher.start(),
                    "ALLOW_ALL_HOSTNAME_VERIFIER disables TLS hostname verification entirely"));
        }

        return findings;
    }

    private Finding finding(SourceBlock block, String text, int offset, String message) {
        int localLine = LineIndex.lineAt(text, offset);
        int fileLine = LineMapper.mapLine(block.startLine(), localLine);
        return new Finding(block.filePath(), fileLine, defaultSeverity(), id(), message);
    }
}
