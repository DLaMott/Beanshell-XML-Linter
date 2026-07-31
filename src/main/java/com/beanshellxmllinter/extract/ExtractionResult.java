package com.beanshellxmllinter.extract;

import java.util.List;

/** Result of {@link SourceExtractor#extract}: either the file parsed, or it didn't. */
public sealed interface ExtractionResult {

    /**
     * The file was well-formed XML.
     *
     * @param blocks   every {@code <Source>} block found, in document order (empty if the file's
     *                 root element declared a non-BeanShell {@code language} or had no {@code <Source>} at all)
     * @param warnings non-fatal issues found during extraction, e.g. a nested {@code <Source>} element
     */
    record Blocks(List<SourceBlock> blocks, List<String> warnings) implements ExtractionResult {
    }

    /**
     * The file was not well-formed XML at all - always {@link com.beanshellxmllinter.model.Severity#ERROR},
     * regardless of {@code --fail-on-warning}.
     *
     * @param message the parser's error message
     * @param line    the line the parser failed at, or -1 if unknown
     */
    record NotWellFormed(String message, int line) implements ExtractionResult {
    }
}
