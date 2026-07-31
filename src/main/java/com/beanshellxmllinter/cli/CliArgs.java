package com.beanshellxmllinter.cli;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Parsed result of {@link ArgParser#parse(String[])}.
 *
 * @param targets          file/directory paths to lint, searched recursively for {@code *.xml}
 * @param failOnWarning    if true, a WARNING-severity finding also makes the run exit non-zero
 *                         (ERROR-severity findings always do, regardless of this flag)
 * @param disabledRuleIds  rule ids to exclude, passed to {@link com.beanshellxmllinter.rules.RuleRegistry#activeRules}
 * @param help             if true, print {@link ArgParser#usage()} and exit without linting
 * @param changedSinceRef  git ref for {@code --changed-since}, or null to lint every file under {@code targets}
 */
public record CliArgs(List<Path> targets, boolean failOnWarning, Set<String> disabledRuleIds, boolean help,
                       String changedSinceRef) {
}
