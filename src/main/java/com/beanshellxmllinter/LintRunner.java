package com.beanshellxmllinter;

import com.beanshellxmllinter.discovery.ChangedFileDiscovery;
import com.beanshellxmllinter.discovery.FileDiscovery;
import com.beanshellxmllinter.extract.ExtractionResult;
import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.extract.SourceExtractor;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.rules.LintRule;
import com.beanshellxmllinter.rules.RuleRegistry;
import com.beanshellxmllinter.syntax.BeanshellSyntaxChecker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.SuppressionDirectives;
import com.beanshellxmllinter.tokenize.SuppressionDirectives.Suppressions;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Wires extraction, syntax checking, and lint rules together. Testable independently of the CLI/System.exit. */
public final class LintRunner {

    /**
     * @param findings     every finding across all scanned files, in discovery order (unsorted -
     *                     {@link com.beanshellxmllinter.report.ConsoleReporter} sorts for display)
     * @param filesScanned every file path that was scanned, regardless of whether it produced findings
     */
    public record LintResult(List<Finding> findings, Set<String> filesScanned) {
    }

    private final SourceExtractor extractor = new SourceExtractor();
    private final BeanshellSyntaxChecker syntaxChecker = new BeanshellSyntaxChecker();

    /**
     * Lints every {@code *.xml} file under {@code targets}. Equivalent to
     * {@code run(targets, disabledRuleIds, null)}.
     *
     * @param targets         file/directory paths to lint, searched recursively
     * @param disabledRuleIds rule ids to skip, as passed to {@code --disable}
     * @return findings from syntax checking and active lint rules, minus anything silenced by
     *         a {@code lint-disable-line}/{@code lint-disable-next-line} comment
     */
    public LintResult run(List<Path> targets, Set<String> disabledRuleIds) {
        return run(targets, disabledRuleIds, null);
    }

    /**
     * @param targets         file/directory paths to lint, searched recursively
     * @param disabledRuleIds rule ids to skip, as passed to {@code --disable}
     * @param changedSinceRef if non-null, lints only *.xml files that differ from this git ref
     *                        (scoped to {@code targets}) instead of every *.xml file under
     *                        {@code targets} - see {@link ChangedFileDiscovery}.
     * @return findings from syntax checking and active lint rules, minus anything silenced by
     *         a {@code lint-disable-line}/{@code lint-disable-next-line} comment
     */
    public LintResult run(List<Path> targets, Set<String> disabledRuleIds, String changedSinceRef) {
        List<Path> files = changedSinceRef == null
                ? FileDiscovery.discover(targets)
                : ChangedFileDiscovery.discoverChanged(changedSinceRef, targets);
        List<LintRule> activeRules = RuleRegistry.activeRules(disabledRuleIds);

        List<Finding> findings = new ArrayList<>();
        Set<String> filesScanned = new LinkedHashSet<>();

        for (Path file : files) {
            String filePath = file.toString();
            filesScanned.add(filePath);

            ExtractionResult result = extractor.extract(file);
            if (result instanceof ExtractionResult.NotWellFormed nwf) {
                findings.add(new Finding(
                        filePath, Math.max(nwf.line(), 0), Severity.ERROR, "xml-not-well-formed", nwf.message()));
            } else if (result instanceof ExtractionResult.Blocks blocks) {
                for (String warning : blocks.warnings()) {
                    findings.add(new Finding(filePath, 0, Severity.WARNING, "xml-nested-source", warning));
                }
                for (SourceBlock block : blocks.blocks()) {
                    MaskResult masked = CommentAndStringMasker.mask(block.content());
                    Suppressions suppressions = SuppressionDirectives.scan(block, masked);

                    List<Finding> blockFindings = new ArrayList<>(syntaxChecker.check(block));
                    for (LintRule rule : activeRules) {
                        blockFindings.addAll(rule.check(block, masked));
                    }
                    for (Finding finding : blockFindings) {
                        int localLine = finding.line() - block.startLine() + 1;
                        if (!suppressions.suppresses(localLine, finding.ruleId())) {
                            findings.add(finding);
                        }
                    }
                }
            }
        }

        return new LintResult(findings, filesScanned);
    }
}
