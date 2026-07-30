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
 * Flags known-broken/weak algorithm names passed to {@code MessageDigest.getInstance(...)} or
 * {@code Cipher.getInstance(...)} (CWE-327). Matches against the *original* (unmasked) content
 * since the algorithm name lives inside the string literal argument - same tradeoff as
 * {@link HardcodedSecretRule}.
 */
public final class WeakCryptoAlgorithmRule implements LintRule {

    private static final Pattern DIGEST = Pattern.compile(
            "MessageDigest\\s*\\.\\s*getInstance\\s*\\(\\s*\"([^\"]*)\"");
    private static final Pattern CIPHER = Pattern.compile(
            "Cipher\\s*\\.\\s*getInstance\\s*\\(\\s*\"([^\"]*)\"");

    private static final Pattern WEAK_DIGEST_NAME = Pattern.compile("(?i)^(MD2|MD4|MD5|SHA-?1)$");
    // Bare "AES" with no mode/padding defaults to AES/ECB/PKCS5Padding in Java - ECB leaks
    // patterns in the plaintext, so it's flagged the same as an explicit weak cipher/mode.
    private static final Pattern WEAK_CIPHER_TRANSFORM = Pattern.compile("(?i)\\b(DES|RC2|RC4|ECB)\\b|^AES$");

    @Override
    public String id() {
        return "weak-crypto-algorithm";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String content = block.content();

        Matcher digestMatcher = DIGEST.matcher(content);
        while (digestMatcher.find()) {
            String algorithm = digestMatcher.group(1);
            if (WEAK_DIGEST_NAME.matcher(algorithm).matches()) {
                findings.add(finding(block, content, digestMatcher.start(),
                        "MessageDigest algorithm '" + algorithm + "' is cryptographically broken/weak"));
            }
        }

        Matcher cipherMatcher = CIPHER.matcher(content);
        while (cipherMatcher.find()) {
            String transform = cipherMatcher.group(1);
            if (WEAK_CIPHER_TRANSFORM.matcher(transform).find()) {
                findings.add(finding(block, content, cipherMatcher.start(),
                        "Cipher transform '" + transform + "' uses a weak algorithm/mode "
                                + "(or defaults to insecure ECB mode)"));
            }
        }

        return findings;
    }

    private Finding finding(SourceBlock block, String content, int offset, String message) {
        int localLine = LineIndex.lineAt(content, offset);
        int fileLine = LineMapper.mapLine(block.startLine(), localLine);
        return new Finding(block.filePath(), fileLine, defaultSeverity(), id(), message);
    }
}
