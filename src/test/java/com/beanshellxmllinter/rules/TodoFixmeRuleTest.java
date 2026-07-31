package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TodoFixmeRuleTest {

    private final TodoFixmeRule rule = new TodoFixmeRule();

    @Test
    void flagsTodoLineComment() {
        List<Finding> findings = check("// TODO: handle null case\nreturn 1;");
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("TODO"));
    }

    @Test
    void flagsFixmeBlockComment() {
        List<Finding> findings = check("/* FIXME this is broken */\nreturn 1;");
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("FIXME"));
    }

    @Test
    void doesNotFlagTodoInsideStringLiteral() {
        List<Finding> findings = check("String s = \"TODO: not a comment\";");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagOrdinaryComment() {
        List<Finding> findings = check("// just a normal comment\nreturn 1;");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
