package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InsecureRandomRuleTest {

    private final InsecureRandomRule rule = new InsecureRandomRule();

    @Test
    void flagsNewRandom() {
        List<Finding> findings = check("Random r = new Random();");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagSecureRandom() {
        List<Finding> findings = check("SecureRandom r = new SecureRandom();");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
