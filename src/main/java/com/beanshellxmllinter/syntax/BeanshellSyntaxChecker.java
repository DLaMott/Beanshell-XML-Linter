package com.beanshellxmllinter.syntax;

import bsh.ParseException;
import bsh.Parser;
import bsh.TokenMgrError;
import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;

import java.io.StringReader;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates the syntax of an extracted BeanShell source block using the real
 * BeanShell parser (bsh 2.0b6) rather than a reimplemented grammar, so acceptance
 * matches (as closely as a Maven-Central-published version can) what IIQ itself
 * would actually parse.
 */
public final class BeanshellSyntaxChecker {

    // JavaCC's standard TokenMgrError message format:
    // "Lexical error at line X, column Y.  Encountered: ..."
    private static final Pattern LEXICAL_ERROR_LINE = Pattern.compile("line (\\d+)");

    /**
     * @param block block to parse
     * @return a single-element list with an ERROR-severity finding
     *         ({@code bsh-syntax-error}, {@code bsh-lexical-error}, or {@code bsh-internal-error})
     *         if the block failed to parse; empty if it parsed cleanly
     */
    public List<Finding> check(SourceBlock block) {
        try {
            Parser parser = new Parser(new StringReader(block.content()));
            boolean eof = false;
            while (!eof) {
                eof = parser.Line();
                parser.popNode();
            }
            return List.of();
        } catch (ParseException e) {
            int bshLine = errorLineOf(e);
            int fileLine = LineMapper.mapLine(block.startLine(), bshLine);
            return List.of(new Finding(block.filePath(), fileLine, Severity.ERROR,
                    "bsh-syntax-error", e.getMessage()));
        } catch (TokenMgrError e) {
            int bshLine = lexicalErrorLineOf(e);
            int fileLine = LineMapper.mapLine(block.startLine(), bshLine);
            return List.of(new Finding(block.filePath(), fileLine, Severity.ERROR,
                    "bsh-lexical-error", e.getMessage()));
        } catch (Throwable t) {
            // bsh 2.0b6 is old code with known crash edge cases on malformed input;
            // one bad file must never abort the whole run.
            int fileLine = LineMapper.mapLine(block.startLine(), -1);
            return List.of(new Finding(block.filePath(), fileLine, Severity.ERROR,
                    "bsh-internal-error", String.valueOf(t)));
        }
    }

    private static int errorLineOf(ParseException e) {
        try {
            int line = e.getErrorLineNumber();
            if (line > 0) {
                return line;
            }
        } catch (RuntimeException ignored) {
            // Known bsh edge case (SourceForge bsh bug #257): some ParseExceptions
            // are constructed without a token, making getErrorLineNumber() unsafe.
        }
        if (e.currentToken != null) {
            return e.currentToken.beginLine;
        }
        return -1;
    }

    private static int lexicalErrorLineOf(TokenMgrError e) {
        String message = e.getMessage();
        if (message == null) {
            return -1;
        }
        Matcher matcher = LEXICAL_ERROR_LINE.matcher(message);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }
}
