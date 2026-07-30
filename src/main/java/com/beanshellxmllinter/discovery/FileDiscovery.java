package com.beanshellxmllinter.discovery;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class FileDiscovery {

    private FileDiscovery() {
    }

    /** Recursively discovers *.xml files under the given files/directories, sorted for deterministic output. */
    public static List<Path> discover(List<Path> targets) {
        return targets.stream()
                .flatMap(FileDiscovery::expand)
                .filter(FileDiscovery::isXmlFile)
                .sorted()
                .distinct()
                .toList();
    }

    private static Stream<Path> expand(Path target) {
        if (Files.isDirectory(target)) {
            try {
                return Files.walk(target);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return Stream.of(target);
    }

    private static boolean isXmlFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot >= 0 && name.substring(dot + 1).equalsIgnoreCase("xml");
    }
}
