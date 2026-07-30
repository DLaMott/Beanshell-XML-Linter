package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SensitiveDataLoggingRuleTest {

    private final SensitiveDataLoggingRule rule = new SensitiveDataLoggingRule();

    @Test
    void flagsLoggingVariableNamedPassword() {
        List<Finding> findings = check("log.info(\"login attempt: \" + password);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsSystemOutPrintlnOfToken() {
        List<Finding> findings = check("System.out.println(\"token=\" + token);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagWhenWordOnlyAppearsInsideStringLiteral() {
        List<Finding> findings = check("log.info(\"Please enter your password below\");");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagUnrelatedLogging() {
        List<Finding> findings = check("log.info(\"user \" + userName + \" logged in\");");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
