package com.beanshellxmllinter.cli;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public record CliArgs(List<Path> targets, boolean failOnWarning, Set<String> disabledRuleIds, boolean help,
                       String changedSinceRef) {
}
