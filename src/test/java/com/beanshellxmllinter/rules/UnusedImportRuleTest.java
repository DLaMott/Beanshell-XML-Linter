package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnusedImportRuleTest {

    private final UnusedImportRule rule = new UnusedImportRule();

    @Test
    void flagsImportNeverReferencedElsewhere() {
        List<Finding> findings = check("import java.util.HashMap;\nList x = new ArrayList();");
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("java.util.HashMap"));
    }

    @Test
    void doesNotFlagImportUsedElsewhere() {
        List<Finding> findings = check("import java.util.HashMap;\nMap m = new HashMap();");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagWildcardImport() {
        List<Finding> findings = check("import sailpoint.object.*;");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagUsageThatOnlyAppearsInAComment() {
        // usage only inside a comment doesn't count - the class isn't actually referenced
        List<Finding> findings = check("import java.util.HashMap;\n// used to use HashMap here\nreturn null;");
        assertEquals(1, findings.size());
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
