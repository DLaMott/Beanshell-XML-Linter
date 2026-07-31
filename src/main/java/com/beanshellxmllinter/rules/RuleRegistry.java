package com.beanshellxmllinter.rules;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Holds the built-in {@link LintRule} set and applies {@code --disable} filtering. */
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
            new SqlInjectionRiskRule(),
            new LdapInjectionRiskRule(),
            new PathTraversalRiskRule(),
            new SsrfRiskRule(),
            new UnsafeReflectionRule()
    );

    private RuleRegistry() {
    }

    /**
     * @param disabledRuleIds ids to exclude, as passed to {@code --disable} (unrecognized ids are ignored)
     * @return built-in rules whose id isn't in {@code disabledRuleIds}, in registration order
     */
    public static List<LintRule> activeRules(Set<String> disabledRuleIds) {
        Map<String, LintRule> byId = new LinkedHashMap<>();
        for (LintRule rule : BUILTIN_RULES) {
            if (!disabledRuleIds.contains(rule.id())) {
                byId.put(rule.id(), rule);
            }
        }
        return List.copyOf(byId.values());
    }

    /** @return every built-in rule's id, in registration order, regardless of {@code --disable}. */
    public static List<String> allRuleIds() {
        return BUILTIN_RULES.stream().map(LintRule::id).toList();
    }
}
