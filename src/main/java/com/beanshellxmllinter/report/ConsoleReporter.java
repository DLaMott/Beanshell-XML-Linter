package com.beanshellxmllinter.report;

import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;

import java.io.PrintStream;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class ConsoleReporter {

    private final PrintStream out;

    public ConsoleReporter(PrintStream out) {
        this.out = out;
    }

    /** Prints findings and returns the process exit code. */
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
