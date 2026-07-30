package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WildcardImportRuleTest {

    private final WildcardImportRule rule = new WildcardImportRule();

    @Test
    void flagsWildcardImport() {
        List<Finding> findings = check("import sailpoint.object.*;");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsStaticWildcardImport() {
        List<Finding> findings = check("import static java.lang.Math.*;");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagExplicitImport() {
        List<Finding> findings = check("import sailpoint.object.Filter;");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
