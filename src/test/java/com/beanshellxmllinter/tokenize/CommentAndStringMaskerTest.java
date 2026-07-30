package com.beanshellxmllinter.tokenize;

import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentAndStringMaskerTest {

    @Test
    void blanksLineComment() {
        String source = "int x = 1; // System.exit(0) is bad\nint y = 2;";
        MaskResult result = CommentAndStringMasker.mask(source);
        assertFalse(result.masked().contains("System.exit"));
        assertTrue(result.masked().contains("int y = 2;"));
        assertEquals(source.length(), result.masked().length());
    }

    @Test
    void blanksBlockCommentSpanningLines() {
        String source = "int x = 1;\n/* System.exit(0)\n   more text */\nint y = 2;";
        MaskResult result = CommentAndStringMasker.mask(source);
        assertFalse(result.masked().contains("System.exit"));
        assertTrue(result.masked().contains("int y = 2;"));
        // Line count must be preserved so downstream line-number math stays valid.
        assertEquals(source.chars().filter(c -> c == '\n').count(),
                result.masked().chars().filter(c -> c == '\n').count());
    }

    @Test
    void blanksStringLiteralContents() {
        String source = "String msg = \"System.exit(0) is bad\";";
        MaskResult result = CommentAndStringMasker.mask(source);
        assertFalse(result.masked().contains("System.exit"));
        assertTrue(result.masked().contains("String msg ="));
    }

    @Test
    void handlesEscapedQuoteInsideString() {
        String source = "String msg = \"He said \\\"hi\\\"\"; int z = 3;";
        MaskResult result = CommentAndStringMasker.mask(source);
        assertTrue(result.masked().contains("int z = 3;"));
    }

    @Test
    void reportsCommentSpansForTodoScanning() {
        String source = "// TODO: fix this\nint x = 1;";
        MaskResult result = CommentAndStringMasker.mask(source);
        assertEquals(1, result.commentSpans().size());
        String spanText = source.substring(result.commentSpans().get(0).startOffset(),
                result.commentSpans().get(0).endOffset());
        assertTrue(spanText.contains("TODO"));
    }
}
