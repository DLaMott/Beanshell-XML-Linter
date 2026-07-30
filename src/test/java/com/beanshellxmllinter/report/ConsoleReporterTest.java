package com.beanshellxmllinter.report;

import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleReporterTest {

    private ConsoleReporter reporter(ByteArrayOutputStream out) {
        return new ConsoleReporter(new PrintStream(out));
    }

    @Test
    void noFindingsExitsZero() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int code = reporter(out).report(List.of(), Set.of("a.xml"), false);
        assertEquals(0, code);
    }

    @Test
    void warningOnlyExitsZeroByDefault() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Finding warning = new Finding("a.xml", 1, Severity.WARNING, "system-exit-call", "msg");
        int code = reporter(out).report(List.of(warning), Set.of("a.xml"), false);
        assertEquals(0, code);
    }

    @Test
    void warningWithFailOnWarningExitsOne() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Finding warning = new Finding("a.xml", 1, Severity.WARNING, "system-exit-call", "msg");
        int code = reporter(out).report(List.of(warning), Set.of("a.xml"), true);
        assertEquals(1, code);
    }

    @Test
    void errorAlwaysExitsOneRegardlessOfFlag() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Finding error = new Finding("a.xml", 1, Severity.ERROR, "bsh-syntax-error", "msg");

        int codeWithoutFlag = reporter(out).report(List.of(error), Set.of("a.xml"), false);
        assertEquals(1, codeWithoutFlag);

        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        int codeWithFlag = reporter(out2).report(List.of(error), Set.of("a.xml"), true);
        assertEquals(1, codeWithFlag);
    }

    @Test
    void printsFindingLineForEachFinding() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Finding error = new Finding("a.xml", 42, Severity.ERROR, "bsh-syntax-error", "bad token");
        reporter(out).report(List.of(error), Set.of("a.xml"), false);
        String text = out.toString();
        assertEquals(true, text.contains("a.xml:42: [ERROR] [bsh-syntax-error] bad token"));
    }
}
