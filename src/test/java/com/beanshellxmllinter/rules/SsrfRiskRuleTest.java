package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SsrfRiskRuleTest {

    private final SsrfRiskRule rule = new SsrfRiskRule();

    @Test
    void flagsUrlBuiltFromVariable() {
        List<Finding> findings = check("URL u = new URL(endpoint);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsUrlBuiltViaConcatenation() {
        List<Finding> findings = check("URL u = new URL(baseUrl + path);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagFixedLiteralUrl() {
        List<Finding> findings = check("URL u = new URL(\"https://internal.example.com/api\");");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
