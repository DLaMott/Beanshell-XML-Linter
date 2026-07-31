package com.beanshellxmllinter.tokenize;

/** Maps a character offset within a source string to a 1-based line number. */
public final class LineIndex {

    private LineIndex() {
    }

    /**
     * @param text   text to scan
     * @param offset character offset into {@code text}; clamped to {@code text}'s length if past the end
     * @return the 1-based line number containing {@code offset}
     */
    public static int lineAt(String text, int offset) {
        int line = 1;
        int limit = Math.min(offset, text.length());
        for (int i = 0; i < limit; i++) {
            if (text.charAt(i) == '\n') {
                line++;
            }
        }
        return line;
    }
}
