package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InsecureDeserializationRuleTest {

    private final InsecureDeserializationRule rule = new InsecureDeserializationRule();

    @Test
    void flagsObjectInputStreamConstruction() {
        List<Finding> findings = check("ObjectInputStream in = new ObjectInputStream(bais);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsReadObjectCall() {
        List<Finding> findings = check("Object o = in.readObject();");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagUnrelatedStreams() {
        List<Finding> findings = check("FileInputStream in = new FileInputStream(path);");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
