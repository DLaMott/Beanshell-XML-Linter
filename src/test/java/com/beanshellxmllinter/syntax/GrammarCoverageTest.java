package com.beanshellxmllinter.syntax;

import bsh.Parser;
import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Documents the actual boundary of what the vendored bsh version can and can't
 * parse, established empirically (see the {@code bsh.version} property comment
 * in pom.xml for the full story). These are regression markers, not aspirational
 * assertions: the "unsupported" cases are expected to keep failing until/unless
 * upstream BeanShell improves its grammar coverage. If one of them starts
 * passing after a version bump, update this test (and reconsider whether the
 * corresponding real-world construct should move out of documented-limitation
 * status).
 */
class GrammarCoverageTest {

    private static void parse(String code) throws Exception {
        Parser parser = new Parser(new StringReader(code));
        boolean eof = false;
        while (!eof) {
            eof = parser.Line();
            parser.popNode();
        }
    }

    @Test
    void supportsSingleLevelGenericDeclaration() {
        assertDoesNotThrow(() -> parse("List<String> x = new ArrayList<String>();"));
    }

    @Test
    void supportsEnhancedFor() {
        assertDoesNotThrow(() -> parse("for (String s : list) { print(s); }"));
    }

    @Test
    void supportsSwitchStatement() {
        assertDoesNotThrow(() -> parse("switch(x){ case 1: break; default: break; }"));
    }

    @Test
    void doesNotSupportDiamondOperator() {
        assertThrows(Exception.class, () -> parse("List<String> x = new ArrayList<>();"));
    }

    @Test
    void doesNotSupportNestedGenerics() {
        assertThrows(Exception.class, () -> parse("Map<String, List<String>> x = null;"));
    }

    @Test
    void doesNotSupportTryWithResources() {
        assertThrows(Exception.class, () -> parse("try (java.io.Closeable c = null) { }"));
    }
}
