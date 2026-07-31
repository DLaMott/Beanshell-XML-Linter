package com.beanshellxmllinter.tokenize;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.SuppressionDirectives.Suppressions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuppressionDirectivesTest {

    @Test
    void nextLineDirectiveSuppressesFollowingLineOnly() {
        Suppressions suppressions = scan("""
                // lint-disable-next-line hardcoded-secret
                String password = "hunter2";
                String other = "hunter2";
                """);

        assertTrue(suppressions.suppresses(2, "hardcoded-secret"));
        assertFalse(suppressions.suppresses(3, "hardcoded-secret"));
    }

    @Test
    void sameLineDirectiveSuppressesItsOwnLine() {
        Suppressions suppressions = scan("""
                String password = "hunter2"; // lint-disable-line hardcoded-secret
                """);

        assertTrue(suppressions.suppresses(1, "hardcoded-secret"));
    }

    @Test
    void directiveOnlySuppressesListedRuleId() {
        Suppressions suppressions = scan("""
                // lint-disable-next-line todo-fixme-comment
                String password = "hunter2";
                """);

        assertFalse(suppressions.suppresses(2, "hardcoded-secret"));
    }

    @Test
    void directiveAcceptsMultipleCommaSeparatedRuleIds() {
        Suppressions suppressions = scan("""
                // lint-disable-next-line hardcoded-secret,todo-fixme-comment
                String password = "hunter2"; // TODO fix this
                """);

        assertTrue(suppressions.suppresses(2, "hardcoded-secret"));
        assertTrue(suppressions.suppresses(2, "todo-fixme-comment"));
    }

    @Test
    void ordinaryCommentIsNotADirective() {
        Suppressions suppressions = scan("""
                // just a normal comment
                String password = "hunter2";
                """);

        assertFalse(suppressions.suppresses(2, "hardcoded-secret"));
    }

    private Suppressions scan(String source) {
        SourceBlock block = new SourceBlock("test.xml", 1, source);
        MaskResult masked = CommentAndStringMasker.mask(source);
        return SuppressionDirectives.scan(block, masked);
    }
}
