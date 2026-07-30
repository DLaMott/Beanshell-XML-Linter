package com.beanshellxmllinter.rules;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RuleRegistry {

    private static final List<LintRule> BUILTIN_RULES = List.of(
            new EmptyCatchBlockRule(),
            new SystemExitRule(),
            new BroadCatchRule(),
            new HardcodedSecretRule(),
            new TodoFixmeRule(),
            new PrintStackTraceRule(),
            new WeakCryptoAlgorithmRule(),
            new InsecureRandomRule(),
            new InsecureDeserializationRule(),
            new DisabledTlsVerificationRule(),
            new CommandInjectionRiskRule(),
            new XxeRiskRule(),
            new SensitiveDataLoggingRule(),
            new WildcardImportRule(),
            new UnusedImportRule(),
            new SqlInjectionRiskRule(),
            new LdapInjectionRiskRule(),
            new PathTraversalRiskRule(),
            new SsrfRiskRule(),
            new UnsafeReflectionRule()
    );

    private RuleRegistry() {
    }

    public static List<LintRule> activeRules(Set<String> disabledRuleIds) {
        Map<String, LintRule> byId = new LinkedHashMap<>();
        for (LintRule rule : BUILTIN_RULES) {
            if (!disabledRuleIds.contains(rule.id())) {
                byId.put(rule.id(), rule);
            }
        }
        return List.copyOf(byId.values());
    }

    public static List<String> allRuleIds() {
        return BUILTIN_RULES.stream().map(LintRule::id).toList();
    }
}
