package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.ProblemRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ReadmeGenerator {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ReadmeGenerator() {
    }

    public static void generate(Path projectRoot, StatsCalculator.Stats stats, List<ProblemRecord> problems)
            throws IOException {
        Path docsDir = projectRoot.resolve("docs");
        ChartGenerator.generateAll(docsDir, stats, problems);

        String readme = buildReadme(stats);
        Files.writeString(projectRoot.resolve("README.md"), readme, StandardCharsets.UTF_8);
    }

    private static String buildReadme(StatsCalculator.Stats stats) {
        LocalDate today = LocalDate.now();
        int easy = stats.byDifficulty().getOrDefault(Difficulty.EASY, 0);
        int medium = stats.byDifficulty().getOrDefault(Difficulty.MEDIUM, 0);
        int hard = stats.byDifficulty().getOrDefault(Difficulty.HARD, 0);

        StringBuilder sb = new StringBuilder();
        sb.append("# Problem Solving (Java)\n\n");
        sb.append("> Living algorithms practice repo for LeetCode, Codeforces, and interview prep.\n");
        sb.append("> Solutions in Java with tests, spaced-repetition review, and automated progress tracking.\n\n");
        sb.append("*Last updated: ").append(today.format(DATE_FMT)).append("*\n\n");

        sb.append("## Progress Snapshot\n\n");
        sb.append("| Metric | Count |\n");
        sb.append("|--------|------:|\n");
        sb.append("| **Total solved** | **").append(stats.total()).append("** |\n");
        sb.append("| Easy | ").append(easy).append(" |\n");
        sb.append("| Medium | ").append(medium).append(" |\n");
        sb.append("| Hard | ").append(hard).append(" |\n");
        sb.append("| Solved today | ").append(stats.solvedToday()).append(" |\n");
        sb.append("| Solved this week | ").append(stats.solvedThisWeek()).append(" |\n");
        sb.append("| Due for review | ").append(stats.dueToday()).append(" |\n\n");

        sb.append("## Charts\n\n");
        sb.append("![Difficulty](docs/difficulty-chart.svg)\n\n");
        sb.append("![Platform](docs/platform-chart.svg)\n\n");
        sb.append("![Activity](docs/activity-chart.svg)\n\n");

        sb.append("## Recent Problems\n\n");
        if (stats.recent().isEmpty()) {
            sb.append("_No problems yet. Add your first with the tracker CLI._\n\n");
        } else {
            sb.append("| Date | Problem | Difficulty | Platform | Link |\n");
            sb.append("|------|---------|------------|----------|------|\n");
            for (ProblemRecord p : stats.recent()) {
                String date = p.getSolvedAt() != null ? p.getSolvedAt().format(DATE_FMT) : "-";
                String folderLink = p.getFolderPath() != null
                        ? "[%s](%s)".formatted(p.getTitle(), p.getFolderPath())
                        : p.getTitle();
                sb.append("| ").append(date)
                        .append(" | ").append(folderLink)
                        .append(" | ").append(p.getDifficulty().label())
                        .append(" | ").append(p.getPlatform().label())
                        .append(" | [problem](").append(p.getUrl()).append(") |\n");
            }
            sb.append("\n");
        }

        sb.append("## Review Queue (Due Today)\n\n");
        if (stats.due().isEmpty()) {
            sb.append("_Nothing due today. Great job staying on top of reviews._\n\n");
        } else {
            sb.append("| Problem | Next review | Confidence | Folder |\n");
            sb.append("|---------|-------------|------------|--------|\n");
            for (ProblemRecord p : stats.due()) {
                sb.append("| ").append(p.getTitle())
                        .append(" | ").append(p.getNextReviewAt() != null ? p.getNextReviewAt().format(DATE_FMT) : "-")
                        .append(" | ").append(p.getConfidence())
                        .append(" | ").append(p.getFolderPath() != null ? p.getFolderPath() : "-")
                        .append(" |\n");
            }
            sb.append("\n");
        }

        sb.append("## Daily Workflow\n\n");
        sb.append("Type **`/`** in Cursor: `/ps-day` · `/ps-new` · `/ps-hint` · `/ps-review` · `/ps-submit`\n\n");
        sb.append("**See [DAILY.md](DAILY.md)** — cheat sheet. Code in `problems/.../Solution.java`. Push to GitHub after `/ps-submit`.\n\n");

        sb.append("## Repository Layout\n\n");
        sb.append("```text\n");
        sb.append("ps/\n");
        sb.append("  problems/          # One folder per problem (Solution + tests + metadata)\n");
        sb.append("  tracker/           # problems.json registry\n");
        sb.append("  docs/              # Generated SVG charts (auto-updated)\n");
        sb.append("  src/main/java/     # Tracker CLI and shared utilities\n");
        sb.append("  (repo root) .cursor/commands/  # /ps-day, /ps-new, ...\n");
        sb.append("```\n\n");

        sb.append("## Review Grades\n\n");
        sb.append("| Grade | Meaning | Effect |\n");
        sb.append("|-------|---------|--------|\n");
        sb.append("| `again` | Could not solve from scratch | Review tomorrow |\n");
        sb.append("| `hard` | Solved with significant hints | Shorter interval |\n");
        sb.append("| `good` | Solved with minor struggle | Normal interval growth |\n");
        sb.append("| `easy` | Instant recall | Longer interval |\n\n");

        sb.append("---\n\n");
        sb.append("_Stats and charts are generated locally. Run `-regen` after manual edits to `tracker/problems.json`._\n");

        return sb.toString();
    }
}
