package com.beanshellxmllinter.extract;

/**
 * A single {@code <Source>} block extracted from an IIQ XML file.
 *
 * @param filePath  path of the XML file this block was extracted from
 * @param startLine 1-based file line of the {@code <Source>} open tag, used by
 *                  {@link com.beanshellxmllinter.syntax.LineMapper} to map a match's
 *                  line-within-the-block back to a real file line
 * @param content   the block's raw BeanShell text (CDATA and XML-entity-escaped forms
 *                  both decoded to the same raw text by {@link SourceExtractor})
 */
public record SourceBlock(String filePath, int startLine, String content) {
}
