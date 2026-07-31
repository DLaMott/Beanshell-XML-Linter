package com.beanshellxmllinter.report;

import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;

import java.io.PrintStream;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Formats {@link Finding}s to a stream, one per line, and computes the process exit code. */
public final class ConsoleReporter {

    private final PrintStream out;

    /** @param out stream findings and the summary line are printed to, e.g. {@code System.out} */
    public ConsoleReporter(PrintStream out) {
        this.out = out;
    }

    /**
     * Prints every finding (sorted by file path, then line number) followed by a one-line
     * summary, then computes the exit code.
     *
     * @param findings      findings to print
     * @param filesScanned  every file that was scanned, for the summary line's file count
     * @param failOnWarning if true, a WARNING-severity finding also makes the exit code non-zero
     * @return 1 if any ERROR-severity finding exists, or any WARNING-severity finding exists and
     *         {@code failOnWarning} is true; 0 otherwise
     */
    public int report(List<Finding> findings, Set<String> filesScanned, boolean failOnWarning) {
        List<Finding> sorted = findings.stream()
                .sorted(Comparator.comparing(Finding::filePath).thenComparingInt(Finding::line))
                .toList();

        long errorCount = sorted.stream().filter(f -> f.severity() == Severity.ERROR).count();
        long warningCount = sorted.stream().filter(f -> f.severity() == Severity.WARNING).count();

        for (Finding f : sorted) {
            out.printf("%s:%d: [%s] [%s] %s%n", f.filePath(), f.line(), f.severity(), f.ruleId(), f.message());
        }

        out.printf("%n%d error(s), %d warning(s) across %d file(s) scanned%n",
                errorCount, warningCount, filesScanned.size());

        if (errorCount > 0) {
            return 1;
        }
        if (failOnWarning && warningCount > 0) {
            return 1;
        }
        return 0;
    }
}
