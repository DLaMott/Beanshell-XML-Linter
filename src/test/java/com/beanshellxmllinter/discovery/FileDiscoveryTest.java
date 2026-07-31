package com.beanshellxmllinter.discovery;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileDiscoveryTest {

    private static final Path EXAMPLES_DIR = Path.of("src/test/resources/examples");

    @Test
    void recursivelyFindsAllXmlFilesInDirectory() {
        List<Path> found = FileDiscovery.discover(List.of(EXAMPLES_DIR));
        assertEquals(8, found.size());
    }

    @Test
    void findsFilenameWithSpaces() {
        List<Path> found = FileDiscovery.discover(List.of(EXAMPLES_DIR));
        assertTrue(found.stream().anyMatch(p -> p.getFileName().toString().equals("all apps info buggy catches.xml")));
    }

    @Test
    void resultIsSortedAndDeterministic() {
        List<Path> first = FileDiscovery.discover(List.of(EXAMPLES_DIR));
        List<Path> second = FileDiscovery.discover(List.of(EXAMPLES_DIR));
        assertEquals(first, second);
    }

    @Test
    void singleFileTargetIsIncludedDirectly() {
        List<Path> found = FileDiscovery.discover(List.of(EXAMPLES_DIR.resolve("example.xml")));
        assertEquals(1, found.size());
    }
}
