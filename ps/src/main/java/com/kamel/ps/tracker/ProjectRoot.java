package com.kamel.ps.tracker;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resolves the Maven project directory (ps/) whether the shell cwd is repo root or ps/.
 */
public final class ProjectRoot {
    private ProjectRoot() {
    }

    public static Path resolve() {
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        if (Files.isRegularFile(cwd.resolve("pom.xml"))) {
            return cwd;
        }
        Path nested = cwd.resolve("ps");
        if (Files.isRegularFile(nested.resolve("pom.xml"))) {
            return nested;
        }
        throw new IllegalStateException(
                "Maven project not found. Run commands from repo root or ps/ (expected pom.xml).");
    }

    /** Path prefix for display when cwd is repo root (e.g. ps/problems/...). */
    public static String displayPath(Path projectRoot, String relativePath) {
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        if (projectRoot.equals(cwd)) {
            return relativePath;
        }
        return projectRoot.getFileName() + "/" + relativePath;
    }
}
