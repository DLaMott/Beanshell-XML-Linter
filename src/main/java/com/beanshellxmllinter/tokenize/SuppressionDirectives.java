package com.beanshellxmllinter.tokenize;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.CommentSpan;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Scans a block's comments for ESLint-style suppression directives, so a single
 * finding can be silenced inline instead of disabling a rule for the whole run
 * via {@code --disable}:
 *
 * <pre>{@code
 * // lint-disable-next-line hardcoded-secret
 * String password = "intentionally-fake-for-this-test";
 *
 * String password2 = "also-fake"; // lint-disable-line hardcoded-secret
 * }</pre>
 *
 * Multiple rule ids may be comma-separated on one directive. Only single-line
 * ({@code //}) comments and single-line {@code /* *}{@code /} block comments are
 * recognized as directives - a directive inside a comment that spans multiple
 * lines targets the comment's first line, which isn't meaningful, so those are
 * ignored.
 */
public final class SuppressionDirectives {

    private static final Pattern NEXT_LINE = Pattern.compile("lint-disable-next-line\\s+([\\w,-]+)");
    private static final Pattern SAME_LINE = Pattern.compile("lint-disable-line\\s+([\\w,-]+)");

    /** @param ruleIdsByLocalLine rule ids suppressed per block-local (not file) line number */
    public record Suppressions(Map<Integer, Set<String>> ruleIdsByLocalLine) {

        /**
         * @param localLine block-local (not file) line number, as computed by
         *                  {@code finding.line() - block.startLine() + 1}
         * @param ruleId    id of the rule that produced the finding being checked
         * @return true if a directive on {@code localLine} names {@code ruleId}
         */
        public boolean suppresses(int localLine, String ruleId) {
            Set<String> ruleIds = ruleIdsByLocalLine.get(localLine);
            return ruleIds != null && ruleIds.contains(ruleId);
        }
    }

    private SuppressionDirectives() {
    }

    /**
     * @param block  the block whose comments to scan
     * @param masked {@code block}'s mask result, for its {@link CommentSpan} list
     * @return every suppression directive found, keyed by the block-local line each one targets
     */
    public static Suppressions scan(SourceBlock block, MaskResult masked) {
        Map<Integer, Set<String>> byLine = new HashMap<>();
        String content = block.content();
        for (CommentSpan span : masked.commentSpans()) {
            String text = content.substring(span.startOffset(), Math.min(span.endOffset(), content.length()));
            if (text.indexOf('\n') >= 0) {
                continue;
            }
            addMatches(byLine, NEXT_LINE.matcher(text), span.startLine() + 1);
            addMatches(byLine, SAME_LINE.matcher(text), span.startLine());
        }
        return new Suppressions(byLine);
    }

    private static void addMatches(Map<Integer, Set<String>> byLine, Matcher matcher, int targetLine) {
        if (!matcher.find()) {
            return;
        }
        for (String ruleId : matcher.group(1).split(",")) {
            byLine.computeIfAbsent(targetLine, k -> new HashSet<>()).add(ruleId.trim());
        }
    }
}
