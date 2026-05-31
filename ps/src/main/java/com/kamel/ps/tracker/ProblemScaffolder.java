package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;
import com.kamel.ps.tracker.model.ProblemRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

public final class ProblemScaffolder {
    private ProblemScaffolder() {
    }

    public static String folderPath(Platform platform, Difficulty difficulty, String folderName) {
        String platformDir = platform.name().toLowerCase();
        String diffDir = difficulty == Difficulty.UNKNOWN ? "unknown" : difficulty.name().toLowerCase();
        return "problems/" + platformDir + "/" + diffDir + "/" + folderName;
    }

    public static void scaffold(Path projectRoot, ProblemRecord record) throws IOException {
        Path folder = projectRoot.resolve(record.getFolderPath());
        Files.createDirectories(folder);

        String folderName = folder.getFileName().toString();
        String pkg = ProblemPackages.fromFolderName(folderName);
        Map<String, String> codeVars = Map.of("PACKAGE", pkg);

        writeIfMissing(folder.resolve("Solution.java"),
                TemplateRenderer.render(projectRoot, "Solution.java", codeVars));

        writeIfMissing(folder.resolve("SolutionTest.java"),
                TemplateRenderer.render(projectRoot, "SolutionTest.java", codeVars));

        LocalDate solved = record.getSolvedAt() != null ? record.getSolvedAt() : LocalDate.now();
        Map<String, String> readmeVars = Map.of(
                "TITLE", record.getTitle(),
                "PLATFORM", record.getPlatform().label(),
                "DIFFICULTY", record.getDifficulty().label(),
                "URL", record.getUrl(),
                "SOLVED_AT", solved.toString(),
                "TIME_COMPLEXITY", nullTo(record.getTimeComplexity(), "TBD"),
                "SPACE_COMPLEXITY", nullTo(record.getSpaceComplexity(), "TBD"),
                "NOTES", record.getNotes() != null ? record.getNotes() : "_None yet._");

        writeIfMissing(folder.resolve("README.md"),
                TemplateRenderer.render(projectRoot, "README.md", readmeVars));
    }

    private static void writeIfMissing(Path file, String content) throws IOException {
        if (!Files.exists(file)) {
            Files.writeString(file, content, StandardCharsets.UTF_8);
        }
    }

    private static String nullTo(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
