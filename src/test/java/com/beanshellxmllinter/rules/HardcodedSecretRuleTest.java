package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HardcodedSecretRuleTest {

    private final HardcodedSecretRule rule = new HardcodedSecretRule();

    @Test
    void flagsHardcodedPassword() {
        List<Finding> findings = check("String password = \"hunter2\";");
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("password"));
    }

    @Test
    void flagsHardcodedApiKeyVariants() {
        assertEquals(1, check("String apiKey = \"sk-abc123\";").size());
        assertEquals(1, check("String api_key = \"sk-abc123\";").size());
        assertEquals(1, check("String token = \"abc.def.ghi\";").size());
    }

    @Test
    void doesNotFlagPlaceholderValues() {
        assertEquals(List.of(), check("String password = \"\";"));
        assertEquals(List.of(), check("String password = \"TODO\";"));
        assertEquals(List.of(), check("String password = \"CHANGEME\";"));
        assertEquals(List.of(), check("String password = \"<set-me>\";"));
        assertEquals(List.of(), check("String password = \"${env.PASSWORD}\";"));
    }

    @Test
    void doesNotFlagUnrelatedAssignment() {
        assertEquals(List.of(), check("String username = \"admin\";"));
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
