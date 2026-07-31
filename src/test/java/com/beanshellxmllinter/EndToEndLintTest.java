package com.beanshellxmllinter;

import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndToEndLintTest {

    private static final Path EXAMPLES_DIR = Path.of("src/test/resources/examples");

    private final LintRunner runner = new LintRunner();

    @Test
    void catchesRealSyntaxErrorAtCorrectFileLine() {
        // "all apps info buggy catches.xml" contains a real-world typo ("@and"
        // instead of "&&") that looks like an obvious bug, but the real bsh
        // 2.1.1 grammar actually accepts "@and" as an (unintended) annotation
        // and parses the statement successfully - confirmed empirically, see
        // wellFormedValidSamplesProduceNoErrors below, which includes this file.
        // That's a semantic bug, not a syntax error, and out of scope for a
        // syntax-only checker by design. This fixture is a small synthetic file
        // (not a real IIQ export) with an unambiguous syntax error instead, to
        // still prove the checker and its line-mapping work end-to-end.
        LintRunner.LintResult result = runner.run(
                List.of(EXAMPLES_DIR.resolve("synthetic-syntax-error.xml")), Set.of());

        List<Finding> syntaxErrors = result.findings().stream()
                .filter(f -> f.severity() == Severity.ERROR)
                .filter(f -> f.ruleId().startsWith("bsh-"))
                .toList();

        assertEquals(1, syntaxErrors.size(), "expected exactly one syntax error, got: " + syntaxErrors);
        assertEquals(16, syntaxErrors.get(0).line());
    }

    @Test
    void wellFormedValidSamplesProduceNoErrors() {
        // Includes "all apps info buggy catches.xml" - see
        // catchesRealSyntaxErrorAtCorrectFileLine for why its "@and" typo
        // doesn't actually produce a syntax error.
        for (String name : List.of(
                "example.xml", "ldap-edli-entitlements.xml", "all apps info buggy catches.xml",
                "roles-created-through-api.xml", "single-group-aggregation.xml")) {
            LintRunner.LintResult result = runner.run(List.of(EXAMPLES_DIR.resolve(name)), Set.of());
            List<Finding> errors = result.findings().stream()
                    .filter(f -> f.severity() == Severity.ERROR)
                    .toList();
            assertTrue(errors.isEmpty(), name + " produced unexpected errors: " + errors);
        }
    }

    @Test
    void notWellFormedFileProducesExactlyOneError() {
        LintRunner.LintResult result = runner.run(
                List.of(EXAMPLES_DIR.resolve("not-well-formed-approval-rule.xml")), Set.of());

        assertEquals(1, result.findings().size());
        Finding finding = result.findings().get(0);
        assertEquals("xml-not-well-formed", finding.ruleId());
        assertEquals(Severity.ERROR, finding.severity());
    }

    @Test
    void emptyCatchAndBroadCatchRulesFireOnRealBuggyFile() {
        LintRunner.LintResult result = runner.run(
                List.of(EXAMPLES_DIR.resolve("all apps info buggy catches.xml")), Set.of());

        assertTrue(result.findings().stream().anyMatch(f -> f.ruleId().equals("empty-catch-block")),
                "expected empty-catch-block finding, got: " + result.findings());
        assertTrue(result.findings().stream().anyMatch(f -> f.ruleId().equals("broad-catch")),
                "expected broad-catch finding, got: " + result.findings());
    }

    @Test
    void disablingRuleRemovesItsFindings() {
        LintRunner.LintResult withRule = runner.run(
                List.of(EXAMPLES_DIR.resolve("all apps info buggy catches.xml")), Set.of());
        assertTrue(withRule.findings().stream().anyMatch(f -> f.ruleId().equals("empty-catch-block")));

        LintRunner.LintResult withoutRule = runner.run(
                List.of(EXAMPLES_DIR.resolve("all apps info buggy catches.xml")), Set.of("empty-catch-block"));
        assertTrue(withoutRule.findings().stream().noneMatch(f -> f.ruleId().equals("empty-catch-block")));
    }

    @Test
    void scanningWholeExamplesDirectoryFindsAllFixtureFiles() {
        LintRunner.LintResult result = runner.run(List.of(EXAMPLES_DIR), Set.of());
        assertEquals(8, result.filesScanned().size());
    }

    @Test
    void nonBeanshellRuleLanguageProducesNoFindings() {
        // "non-beanshell-language.xml" has language="powershell" on the root Rule
        // and Source content that isn't valid BeanShell/Java syntax at all. If the
        // language attribute were ignored, this would surface as a bsh-syntax-error.
        LintRunner.LintResult result = runner.run(
                List.of(EXAMPLES_DIR.resolve("non-beanshell-language.xml")), Set.of());

        assertTrue(result.findings().isEmpty(), "expected no findings, got: " + result.findings());
    }
}
