package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.syntax.LineMapper;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.LineIndex;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flags an import whose simple name never appears anywhere else in the block (Google Java Style
 * Guide requires removing unused imports). Wildcard imports are skipped - {@code wildcard-import}
 * already flags those, and there's no single simple name to check for a wildcard anyway.
 *
 * This is textual, not symbol-resolved: it counts occurrences of the bare identifier, so it can't
 * tell an actual type reference from an unrelated local variable that happens to share the name.
 * Expect this to fire often on real-world IIQ rule exports, which commonly accumulate unused
 * imports from copy-paste - that's a real, if noisy, finding, not a bug in the rule.
 */
public final class UnusedImportRule implements LintRule {

    private static final Pattern IMPORT = Pattern.compile("import\\s+(?:static\\s+)?([\\w.]+)(\\.\\*)?\\s*;");

    @Override
    public String id() {
        return "unused-import";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String text = masked.masked();
        Matcher importMatcher = IMPORT.matcher(text);
        while (importMatcher.find()) {
            if (importMatcher.group(2) != null) {
                continue; // wildcard import - handled by WildcardImportRule
            }
            String qualifiedName = importMatcher.group(1);
            int lastDot = qualifiedName.lastIndexOf('.');
            String simpleName = lastDot >= 0 ? qualifiedName.substring(lastDot + 1) : qualifiedName;

            Matcher usageMatcher = Pattern.compile("\\b" + Pattern.quote(simpleName) + "\\b").matcher(text);
            int occurrences = 0;
            while (usageMatcher.find()) {
                occurrences++;
            }

            if (occurrences <= 1) {
                int localLine = LineIndex.lineAt(text, importMatcher.start());
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "Unused import '" + qualifiedName + "'"));
            }
        }
        return findings;
    }
}
