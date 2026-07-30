package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnsafeReflectionRuleTest {

    private final UnsafeReflectionRule rule = new UnsafeReflectionRule();

    @Test
    void flagsClassForNameWithVariableArgument() {
        List<Finding> findings = check("Class c = Class.forName(className);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagFixedLiteralClassName() {
        List<Finding> findings = check("Class c = Class.forName(\"java.util.ArrayList\");");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
