package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrintStackTraceRuleTest {

    private final PrintStackTraceRule rule = new PrintStackTraceRule();

    @Test
    void flagsPrintStackTrace() {
        List<Finding> findings = check("catch (Exception e) { e.printStackTrace(); }");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagLoggerCall() {
        List<Finding> findings = check("catch (Exception e) { log.error(\"failed\", e); }");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
