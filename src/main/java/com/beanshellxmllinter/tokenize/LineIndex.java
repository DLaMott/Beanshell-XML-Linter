package com.beanshellxmllinter.tokenize;

/** Maps a character offset within a source string to a 1-based line number. */
public final class LineIndex {

    private LineIndex() {
    }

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
