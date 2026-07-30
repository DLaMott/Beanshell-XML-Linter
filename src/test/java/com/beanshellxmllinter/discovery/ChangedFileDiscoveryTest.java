package com.beanshellxmllinter.discovery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChangedFileDiscoveryTest {

    @TempDir
    Path repo;

    @BeforeEach
    void initRepo() throws IOException, InterruptedException {
        run(repo, "git", "init", "-q");
        run(repo, "git", "config", "user.email", "test@example.com");
        run(repo, "git", "config", "user.name", "Test");

        write("unchanged.xml", "<a/>");
        write("changed.xml", "<a/>");
        write("not-xml.txt", "hello");
        run(repo, "git", "add", ".");
        run(repo, "git", "commit", "-q", "-m", "base");

        write("changed.xml", "<a>edited</a>");
        write("added.xml", "<b/>");
        run(repo, "git", "add", ".");
        run(repo, "git", "commit", "-q", "-m", "changes");
    }

    @Test
    void findsOnlyChangedAndAddedXmlFilesSinceRef() {
        List<Path> found = ChangedFileDiscovery.discoverChanged("HEAD~1", List.of(Path.of(".")), repo);

        List<String> names = found.stream().map(p -> p.getFileName().toString()).sorted().toList();
        assertEquals(List.of("added.xml", "changed.xml"), names);
    }

    @Test
    void excludesUnchangedAndNonXmlFiles() {
        List<Path> found = ChangedFileDiscovery.discoverChanged("HEAD~1", List.of(Path.of(".")), repo);

        assertTrue(found.stream().noneMatch(p -> p.getFileName().toString().equals("unchanged.xml")));
        assertTrue(found.stream().noneMatch(p -> p.getFileName().toString().equals("not-xml.txt")));
    }

    @Test
    void deletedFileIsExcludedNotErrored() throws IOException, InterruptedException {
        run(repo, "git", "rm", "-q", "unchanged.xml");
        run(repo, "git", "commit", "-q", "-m", "delete");

        List<Path> found = ChangedFileDiscovery.discoverChanged("HEAD~2", List.of(Path.of(".")), repo);

        assertTrue(found.stream().noneMatch(p -> p.getFileName().toString().equals("unchanged.xml")));
    }

    @Test
    void unknownRefThrowsGitDiffException() {
        assertThrows(ChangedFileDiscovery.GitDiffException.class,
                () -> ChangedFileDiscovery.discoverChanged("not-a-real-ref", List.of(Path.of(".")), repo));
    }

    @Test
    void notAGitRepoThrowsGitDiffException(@TempDir Path notARepo) {
        assertThrows(ChangedFileDiscovery.GitDiffException.class,
                () -> ChangedFileDiscovery.discoverChanged("HEAD~1", List.of(Path.of(".")), notARepo));
    }

    private void write(String relativePath, String content) throws IOException {
        Files.writeString(repo.resolve(relativePath), content);
    }

    private static void run(Path directory, String... command) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).directory(directory.toFile()).start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("Command failed: " + String.join(" ", command));
        }
    }
}
