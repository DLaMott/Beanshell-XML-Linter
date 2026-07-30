package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XxeRiskRuleTest {

    private final XxeRiskRule rule = new XxeRiskRule();

    @Test
    void flagsUnhardenedDocumentBuilderFactory() {
        List<Finding> findings = check("DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagWhenHardeningIndicatorPresentAnywhereInBlock() {
        List<Finding> findings = check(
                "DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();\n"
                        + "f.setFeature(\"http://apache.org/xml/features/disallow-doctype-decl\", true);");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
