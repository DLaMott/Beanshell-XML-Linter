package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SystemExitRuleTest {

    private final SystemExitRule rule = new SystemExitRule();

    @Test
    void flagsSystemExit() {
        List<Finding> findings = check("System.exit(1);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsSystemExitWithWhitespace() {
        List<Finding> findings = check("System . exit ( 0 );");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagUnrelatedSystemCall() {
        List<Finding> findings = check("System.currentTimeMillis();");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagSystemExitInsideString() {
        List<Finding> findings = check("String s = \"System.exit(1)\";");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
