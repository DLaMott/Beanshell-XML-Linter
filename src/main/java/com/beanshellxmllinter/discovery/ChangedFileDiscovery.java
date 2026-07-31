package com.beanshellxmllinter.discovery;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Discovers *.xml files that differ from a git ref, for --changed-since. */
public final class ChangedFileDiscovery {

    private ChangedFileDiscovery() {
    }

    /** Thrown when the {@code git diff} subprocess fails, or {@code git} isn't installed/on {@code PATH}. */
    public static final class GitDiffException extends RuntimeException {
        /** @param message shown on stderr; the process then exits with code 2 */
        public GitDiffException(String message) {
            super(message);
        }
    }

    /**
     * Runs {@code git diff --name-only --diff-filter=d <ref> -- <targets>} and returns the
     * *.xml paths it reports (excluding deletions, since there'd be nothing left to lint),
     * sorted and deduplicated like {@link FileDiscovery#discover}. Inherits the JVM's working
     * directory as git's, so this must be run from within (or with targets scoped to) a git
     * working tree - the normal case for a CI job, whose checkout directory is the repo root.
     *
     * @param ref     git ref to diff against (branch, tag, commit)
     * @param targets file/directory paths to scope the diff to
     * @return matching changed {@code *.xml} paths, sorted and deduplicated
     * @throws GitDiffException if the subprocess fails, {@code git} can't be found, or the
     *                          calling thread is interrupted while waiting on it
     */
    public static List<Path> discoverChanged(String ref, List<Path> targets) {
        return discoverChanged(ref, targets, null);
    }

    /**
     * @param repoRoot pins the git subprocess's working directory and how returned paths resolve;
     *                 exists for tests - production callers always pass null (uses the JVM's cwd)
     */
    static List<Path> discoverChanged(String ref, List<Path> targets, Path repoRoot) {
        List<String> command = new ArrayList<>(List.of("git", "diff", "--name-only", "--diff-filter=d", ref, "--"));
        for (Path target : targets) {
            command.add(target.toString());
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            if (repoRoot != null) {
                processBuilder.directory(repoRoot.toFile());
            }
            Process process = processBuilder.start();

            String stdout;
            String stderr;
            try (BufferedReader out = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                 BufferedReader err = new BufferedReader(
                         new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                stdout = out.lines().collect(Collectors.joining("\n"));
                stderr = err.lines().collect(Collectors.joining("\n"));
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new GitDiffException("git diff against '" + ref + "' failed (exit " + exitCode + "): "
                        + (stderr.isBlank() ? "(no output)" : stderr));
            }

            return stdout.lines()
                    .filter(line -> !line.isBlank())
                    .map(line -> repoRoot != null ? repoRoot.resolve(line) : Path.of(line))
                    .filter(FileDiscovery::isXmlFile)
                    .sorted()
                    .distinct()
                    .toList();
        } catch (IOException e) {
            throw new GitDiffException("Could not run git (is it installed and on PATH?): " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GitDiffException("Interrupted while running git diff");
        }
    }
}
