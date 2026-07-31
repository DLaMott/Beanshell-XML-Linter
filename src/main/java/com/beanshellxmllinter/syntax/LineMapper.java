package com.beanshellxmllinter.syntax;

/**
 * Maps a line number reported by bsh's parser (1-based, relative to the extracted
 * {@code <Source>} text fed to it) back to the corresponding line number in the
 * original XML file.
 *
 * Kept as a single small pure function because the exact offset depends on SAX
 * {@link org.xml.sax.Locator} boundary semantics (whether the reported line for a
 * start tag points at the tag itself or the first following text line), which is
 * validated empirically by tests against real fixtures rather than assumed.
 */
public final class LineMapper {

    private LineMapper() {
    }

    /**
     * @param sourceStartLine {@link com.beanshellxmllinter.extract.SourceBlock#startLine()} - the
     *                        file line of the block's {@code <Source>} open tag
     * @param bshLine         1-based line within the block's content, or &lt;1 if unknown
     * @return the corresponding 1-based line in the original XML file; falls back to
     *         {@code sourceStartLine} when {@code bshLine} is unknown
     */
    public static int mapLine(int sourceStartLine, int bshLine) {
        if (bshLine < 1) {
            return sourceStartLine;
        }
        // Content line 1 is whatever trails the "<Source>" open tag on its own
        // line (sourceStartLine), so content line N lands on file line
        // sourceStartLine + (N - 1).
        return sourceStartLine + bshLine - 1;
    }
}
