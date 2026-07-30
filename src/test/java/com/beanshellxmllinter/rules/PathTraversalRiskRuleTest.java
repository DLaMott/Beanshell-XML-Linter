package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PathTraversalRiskRuleTest {

    private final PathTraversalRiskRule rule = new PathTraversalRiskRule();

    @Test
    void flagsFileBuiltViaConcatenation() {
        List<Finding> findings = check("File f = new File(baseDir + fileName);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsPathsGetBuiltViaConcatenation() {
        List<Finding> findings = check("Path p = Paths.get(baseDir + \"/\" + fileName);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagFixedLiteralPath() {
        List<Finding> findings = check("File f = new File(\"/etc/hosts\");");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
