package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LdapInjectionRiskRuleTest {

    private final LdapInjectionRiskRule rule = new LdapInjectionRiskRule();

    @Test
    void flagsDnBuiltViaConcatenation() {
        List<Finding> findings = check(
                "String dn = \"uid=\" + acctId + \",cn=users,dc=example,dc=com\";");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagFixedDnLiteral() {
        List<Finding> findings = check("String dn = \"cn=admin,dc=example,dc=com\";");
        assertEquals(List.of(), findings);
    }

    @Test
    void doesNotFlagUnrelatedConcatenation() {
        List<Finding> findings = check("String msg = \"Hello \" + name;");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
