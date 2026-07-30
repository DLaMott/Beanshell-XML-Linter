package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandInjectionRiskRuleTest {

    private final CommandInjectionRiskRule rule = new CommandInjectionRiskRule();

    @Test
    void flagsRuntimeExec() {
        List<Finding> findings = check("Runtime.getRuntime().exec(command);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsProcessBuilder() {
        List<Finding> findings = check("ProcessBuilder pb = new ProcessBuilder(command);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagUnrelatedRuntimeCalls() {
        List<Finding> findings = check("Runtime.getRuntime().gc();");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
