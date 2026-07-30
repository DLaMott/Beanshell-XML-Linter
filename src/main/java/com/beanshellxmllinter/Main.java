package com.beanshellxmllinter;

import com.beanshellxmllinter.cli.ArgParser;
import com.beanshellxmllinter.cli.CliArgs;
import com.beanshellxmllinter.report.ConsoleReporter;

public final class Main {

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

        LintRunner.LintResult result = new LintRunner().run(cliArgs.targets(), cliArgs.disabledRuleIds());
        int exitCode = new ConsoleReporter(System.out)
                .report(result.findings(), result.filesScanned(), cliArgs.failOnWarning());
        System.exit(exitCode);
    }
}
