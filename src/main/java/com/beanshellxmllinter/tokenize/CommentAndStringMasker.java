package com.beanshellxmllinter.tokenize;

import java.util.ArrayList;
import java.util.List;

/**
 * Pre-pass shared by regex-based lint rules. Blanks out the *contents* of
 * {@code //} line comments, {@code /* *}{@code /} block comments, and
 * {@code "..."}/{@code '...'} literals (honoring {@code \} escapes) while
 * preserving overall length and newline positions, so line numbers computed
 * against the masked text still line up with the original source and rules
 * can't false-positive on pattern text that only appears inside a string or
 * comment.
 */
public final class CommentAndStringMasker {

    public record CommentSpan(int startOffset, int endOffset, int startLine) {
    }

    public record MaskResult(String masked, List<CommentSpan> commentSpans) {
    }

    private CommentAndStringMasker() {
    }

    public static MaskResult mask(String source) {
        char[] chars = source.toCharArray();
        char[] out = new char[chars.length];
        List<CommentSpan> commentSpans = new ArrayList<>();

        int i = 0;
        int line = 1;
        int n = chars.length;
        while (i < n) {
            char c = chars[i];

            if (c == '\n') {
                out[i] = '\n';
                line++;
                i++;
                continue;
            }

            // Line comment.
            if (c == '/' && i + 1 < n && chars[i + 1] == '/') {
                int start = i;
                int startLine = line;
                out[i] = ' ';
                out[i + 1] = ' ';
                i += 2;
                while (i < n && chars[i] != '\n') {
                    out[i] = ' ';
                    i++;
                }
                commentSpans.add(new CommentSpan(start, i, startLine));
                continue;
            }

            // Block comment.
            if (c == '/' && i + 1 < n && chars[i + 1] == '*') {
                int start = i;
                int startLine = line;
                out[i] = ' ';
                out[i + 1] = ' ';
                i += 2;
                while (i < n && !(chars[i] == '*' && i + 1 < n && chars[i + 1] == '/')) {
                    if (chars[i] == '\n') {
                        out[i] = '\n';
                        line++;
                    } else {
                        out[i] = ' ';
                    }
                    i++;
                }
                if (i < n) {
                    out[i] = ' ';
                    out[i + 1] = ' ';
                    i += 2;
                }
                commentSpans.add(new CommentSpan(start, i, startLine));
                continue;
            }

            // String or char literal.
            if (c == '"' || c == '\'') {
                char quote = c;
                out[i] = c;
                i++;
                while (i < n && chars[i] != quote) {
                    if (chars[i] == '\\' && i + 1 < n) {
                        out[i] = ' ';
                        i++;
                        out[i] = chars[i] == '\n' ? '\n' : ' ';
                        if (chars[i] == '\n') {
                            line++;
                        }
                        i++;
                        continue;
                    }
                    if (chars[i] == '\n') {
                        // Unterminated literal spilling across a line; bail out of
                        // masking this literal rather than eating the rest of the file.
                        break;
                    }
                    out[i] = ' ';
                    i++;
                }
                if (i < n && chars[i] == quote) {
                    out[i] = quote;
                    i++;
                }
                continue;
            }

            out[i] = c;
            i++;
        }

        return new MaskResult(new String(out), commentSpans);
    }
}
