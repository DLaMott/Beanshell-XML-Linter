package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisabledTlsVerificationRuleTest {

    private final DisabledTlsVerificationRule rule = new DisabledTlsVerificationRule();

    @Test
    void flagsEmptyCheckServerTrusted() {
        List<Finding> findings = check(
                "public void checkServerTrusted(X509Certificate[] certs, String authType) {}");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsAllowAllHostnameVerifier() {
        List<Finding> findings = check(
                "conn.setHostnameVerifier(SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagRealValidationBody() {
        List<Finding> findings = check(
                "public void checkServerTrusted(X509Certificate[] certs, String authType) {\n"
                        + "    defaultTrustManager.checkServerTrusted(certs, authType);\n"
                        + "}");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
