package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;

import java.util.List;

/**
 * A pluggable style/anti-pattern check, run once per {@link SourceBlock} by {@link com.beanshellxmllinter.LintRunner}.
 * Implementations are registered in {@link RuleRegistry#BUILTIN_RULES} to be picked up by default
 * and made disableable via {@code --disable}.
 */
public interface LintRule {

    /**
     * @return this rule's stable, kebab-case identifier. It's a public interface (used by both
     *         {@code --disable <id>} and {@code lint-disable-line}/{@code lint-disable-next-line}
     *         suppression comments), so don't rename an existing one without good reason.
     */
    String id();

    /**
     * @return the severity {@link Finding}s from this rule carry when not overridden elsewhere.
     *         Convention: {@code WARNING} for every rule in this project - {@code ERROR} is
     *         reserved for the syntax/XML-parse checks in {@link com.beanshellxmllinter.LintRunner},
     *         since those always fail the build regardless of {@code --fail-on-warning}.
     */
    Severity defaultSeverity();

    /**
     * @param block  the original extracted source block (used for file path / line offset)
     * @param masked the pre-computed comment/string masking of block.content(), shared
     *               across all rules so the masking pass only runs once per block
     * @return findings from this rule for this block; empty if none
     */
    List<Finding> check(SourceBlock block, MaskResult masked);
}
