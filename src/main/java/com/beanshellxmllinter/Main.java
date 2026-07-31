package com.beanshellxmllinter;

import com.beanshellxmllinter.cli.ArgParser;
import com.beanshellxmllinter.cli.CliArgs;
import com.beanshellxmllinter.discovery.ChangedFileDiscovery;
import com.beanshellxmllinter.report.ConsoleReporter;

/** CLI entry point: wires {@link ArgParser}, {@link LintRunner}, and {@link ConsoleReporter} together. */
public final class Main {

    /**
     * @param args CLI arguments; see {@link ArgParser#usage()} for the supported flags.
     *             On exit: 0 if linting found no failing findings, 1 if it did, 2 on a
     *             usage error, an unresolvable {@code --changed-since} ref, or a missing
     *             {@code git} binary.
     */
    public static void main(String[] args) {
        CliArgs cliArgs;
        try {
            cliArgs = ArgParser.parse(args);
        } catch (ArgParser.ArgParseException e) {
            System.err.println(e.getMessage());
            System.err.println();
            System.err.print(ArgParser.usage());
            System.exit(2);
            return;
        }

        if (cliArgs.help()) {
            System.out.print(ArgParser.usage());
            System.exit(0);
            return;
        }

        LintRunner.LintResult result;
        try {
            result = new LintRunner().run(cliArgs.targets(), cliArgs.disabledRuleIds(), cliArgs.changedSinceRef());
        } catch (ChangedFileDiscovery.GitDiffException e) {
            System.err.println(e.getMessage());
            System.exit(2);
            return;
        }
        int exitCode = new ConsoleReporter(System.out)
                .report(result.findings(), result.filesScanned(), cliArgs.failOnWarning());
        System.exit(exitCode);
    }
}
