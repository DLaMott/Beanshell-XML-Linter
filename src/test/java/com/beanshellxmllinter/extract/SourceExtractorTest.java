package com.beanshellxmllinter.extract;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SourceExtractorTest {

    private static final Path EXAMPLES_DIR = Path.of("src/test/resources/examples");

    private final SourceExtractor extractor = new SourceExtractor();

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void extractsExactlyOneBlockFromWellFormedRuleFile() {
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("example.xml"));
        ExtractionResult.Blocks blocks = assertInstanceOf(ExtractionResult.Blocks.class, result);
        assertEquals(1, blocks.blocks().size());
        assertTrue(blocks.warnings().isEmpty());
    }

    @Test
    void entityEscapedSourceDecodesToRawOperators() {
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("example.xml"));
        ExtractionResult.Blocks blocks = assertInstanceOf(ExtractionResult.Blocks.class, result);
        String content = blocks.blocks().get(0).content();
        assertTrue(content.contains("&&"), "expected decoded '&&' in: " + content);
        assertFalse(content.contains("&amp;"), "should not contain raw entity text");
    }

    @Test
    void cdataSourceDecodesToRawOperators() {
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("single-group-aggregation.xml"));
        ExtractionResult.Blocks blocks = assertInstanceOf(ExtractionResult.Blocks.class, result);
        assertEquals(1, blocks.blocks().size());
        String content = blocks.blocks().get(0).content();
        assertTrue(content.contains("&&"), "expected decoded '&&' in: " + content);
    }

    @Test
    void notWellFormedFileReportsErrorInsteadOfThrowing() {
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("not-well-formed-approval-rule.xml"));
        assertInstanceOf(ExtractionResult.NotWellFormed.class, result);
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void doesNotHangOnUnresolvableExternalDtd() {
        // All well-formed samples reference a DOCTYPE for "sailpoint.dtd" that
        // doesn't exist locally or over the network. If DTD-fetch neutralization
        // isn't working, this call would hang or throw a network-related error.
        for (String name : List.of(
                "example.xml", "ldap-edli-entitlements.xml", "roles-created-through-api.xml", "single-group-aggregation.xml")) {
            ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve(name));
            assertInstanceOf(ExtractionResult.Blocks.class, result, "failed on " + name);
        }
    }

    @Test
    void reportsStartLineOfSourceOpenTag() {
        // "all apps info buggy catches.xml" has <Source> on file line 4.
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("all apps info buggy catches.xml"));
        ExtractionResult.Blocks blocks = assertInstanceOf(ExtractionResult.Blocks.class, result);
        assertEquals(4, blocks.blocks().get(0).startLine());
    }

    @Test
    void skipsSourceBlockWhenRootRuleLanguageIsNotBeanshell() {
        ExtractionResult result = extractor.extract(EXAMPLES_DIR.resolve("non-beanshell-language.xml"));
        ExtractionResult.Blocks blocks = assertInstanceOf(ExtractionResult.Blocks.class, result);
        assertTrue(blocks.blocks().isEmpty(), "expected no blocks extracted, got: " + blocks.blocks());
    }
}
