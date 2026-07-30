package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqlInjectionRiskRuleTest {

    private final SqlInjectionRiskRule rule = new SqlInjectionRiskRule();

    @Test
    void flagsConcatenatedSqlPassedToExecuteQuery() {
        List<Finding> findings = check("stmt.executeQuery(\"SELECT * FROM t WHERE id=\" + id);");
        assertEquals(1, findings.size());
    }

    @Test
    void flagsConcatenatedSqlPassedToExecuteUpdate() {
        List<Finding> findings = check("stmt.executeUpdate(\"DELETE FROM t WHERE id=\" + id);");
        assertEquals(1, findings.size());
    }

    @Test
    void doesNotFlagFixedQueryOrBindParameter() {
        List<Finding> findings = check(
                "stmt.executeQuery(\"SELECT * FROM t\");\n"
                        + "preparedStmt.execute(sql);");
        assertEquals(List.of(), findings);
    }

    private List<Finding> check(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return rule.check(block, masked);
    }
}
