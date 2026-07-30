package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeakCryptoAlgorithmRuleTest {

    private final WeakCryptoAlgorithmRule rule = new WeakCryptoAlgorithmRule();

    @Test
    void flagsMd5Digest() {
        List<Finding> findings = check("MessageDigest md = MessageDigest.getInstance(\"MD5\");");
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("MD5"));
    }

    @Test
    void flagsDesCipher() {
        List<Finding> findings = check("Cipher c = Cipher.getInstance(\"DES/ECB/PKCS5Padding\");");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsBareAesWithNoModeSpecified() {
        List<Finding> findings = check("Cipher c = Cipher.getInstance(\"AES\");");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagSha256OrAesGcm() {
        List<Finding> findings = check(
                "MessageDigest md = MessageDigest.getInstance(\"SHA-256\");\n"
                        + "Cipher c = Cipher.getInstance(\"AES/GCM/NoPadding\");");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
