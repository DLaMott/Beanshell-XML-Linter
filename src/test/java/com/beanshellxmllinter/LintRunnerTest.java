package com.beanshellxmllinter;

import com.beanshellxmllinter.model.Finding;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Covers suppression-comment handling, which sits in LintRunner rather than in any one rule. */
class LintRunnerTest {

    private final LintRunner runner = new LintRunner();

    @Test
    void lintDisableNextLineSuppressesOnlyItsTargetLine(@TempDir Path dir) throws IOException {
        Path file = writeRule(dir, """
                <?xml version='1.0' encoding='UTF-8'?>
                <Rule language="beanshell" name="Suppression Test">
                    <Source>
                        // lint-disable-next-line hardcoded-secret
                        String password = "hunter2";
                        String secret = "hunter2";
                    </Source>
                </Rule>
                """);

        LintRunner.LintResult result = runner.run(List.of(file), Set.of());

        List<Finding> secretFindings = result.findings().stream()
                .filter(f -> f.ruleId().equals("hardcoded-secret"))
                .toList();
        assertEquals(1, secretFindings.size(), "expected exactly one unsuppressed finding, got: " + secretFindings);
        assertTrue(secretFindings.get(0).message().contains("secret"));
    }

    @Test
    void lintDisableLineSuppressesFindingOnSameLine(@TempDir Path dir) throws IOException {
        Path file = writeRule(dir, """
                <?xml version='1.0' encoding='UTF-8'?>
                <Rule language="beanshell" name="Suppression Test">
                    <Source>
                        String password = "hunter2"; // lint-disable-line hardcoded-secret
                    </Source>
                </Rule>
                """);

        LintRunner.LintResult result = runner.run(List.of(file), Set.of());

        assertFalse(result.findings().stream().anyMatch(f -> f.ruleId().equals("hardcoded-secret")));
    }

    private Path writeRule(Path dir, String xml) throws IOException {
        Path file = dir.resolve("rule.xml");
        Files.writeString(file, xml, StandardCharsets.UTF_8);
        return file;
    }
}
