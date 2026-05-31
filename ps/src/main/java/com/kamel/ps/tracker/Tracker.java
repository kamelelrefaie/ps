package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.ProblemRecord;
import com.kamel.ps.tracker.model.ReviewGrade;

import static com.kamel.ps.tracker.model.Difficulty.EASY;
import static com.kamel.ps.tracker.model.Difficulty.HARD;
import static com.kamel.ps.tracker.model.Difficulty.MEDIUM;

import java.time.LocalDate;

public final class Tracker {
    public static void main(String[] args) {
        try {
            System.exit(run(args));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    static int run(String[] args) throws Exception {
        if (args.length == 0) {
            printHelp();
            return 1;
        }

        TrackerService service = new TrackerService(ProjectRoot.resolve(), LocalDate.now());
        String cmd = args[0];

        return switch (cmd) {
            case "-add" -> handleAdd(service, args);
            case "-stats" -> handleStats(service);
            case "-due" -> handleDue(service);
            case "-review" -> handleReview(service, args);
            case "-regen" -> {
                service.regenerate();
                printRegenSummary(service);
                yield 0;
            }
            case "-submit" -> {
                StatsCalculator.Stats stats = service.finishSubmit();
                printRegenSummary(service);
                printStatsBrief(stats);
                yield 0;
            }
            case "-help", "--help" -> {
                printHelp();
                yield 0;
            }
            default -> {
                System.err.println("Unknown command: " + cmd);
                printHelp();
                yield 1;
            }
        };
    }

    private static int handleAdd(TrackerService service, String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: -add URL [difficulty] [leetcode-number]");
            return 1;
        }
        Difficulty difficulty = args.length >= 3
                ? UrlParser.parseDifficultyArg(args[2])
                : Difficulty.UNKNOWN;
        String lcNumber = args.length >= 4 ? args[3] : null;
        UrlParser.ParsedUrl parsed = UrlParser.parse(args[1]);
        service.add(args[1], difficulty, lcNumber);

        ProblemRecord added = service.getRegistry().findById(parsed.id()).orElseThrow();
        System.out.println("Added: " + added.getTitle());
        System.out.println("  id:     " + added.getId());
        System.out.println("  folder: " + ProjectRoot.displayPath(service.getProjectRoot(), added.getFolderPath()));
        System.out.println("  review: next on " + added.getNextReviewAt());
        return 0;
    }

    private static int handleStats(TrackerService service) {
        StatsCalculator.Stats stats = service.stats();
        System.out.println("=== Problem Solving Stats ===");
        System.out.println("Total:          " + stats.total());
        System.out.println("Easy:           " + stats.byDifficulty().get(EASY));
        System.out.println("Medium:         " + stats.byDifficulty().get(MEDIUM));
        System.out.println("Hard:           " + stats.byDifficulty().get(HARD));
        System.out.println("Solved today:   " + stats.solvedToday());
        System.out.println("Solved week:    " + stats.solvedThisWeek());
        System.out.println("Due for review: " + stats.dueToday());
        return 0;
    }

    private static int handleDue(TrackerService service) {
        StatsCalculator.Stats stats = service.stats();
        if (stats.due().isEmpty()) {
            System.out.println("No problems due for review today.");
            return 0;
        }
        System.out.println("=== Due for Review ===");
        for (ProblemRecord p : stats.due()) {
            String folder = ProjectRoot.displayPath(service.getProjectRoot(), p.getFolderPath());
            System.out.printf("  %-20s  id=%-20s  folder=%s%n", p.getTitle(), p.getId(), folder);
        }
        return 0;
    }

    private static int handleReview(TrackerService service, String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: -review PROBLEM_ID again|hard|good|easy");
            return 1;
        }
        ReviewGrade grade = ReviewGrade.fromString(args[2]);
        service.recordReview(args[1], grade);

        ProblemRecord record = service.getRegistry().findById(args[1]).orElseThrow();
        System.out.println("Review recorded for: " + record.getTitle());
        System.out.println("  grade:    " + grade.name().toLowerCase());
        System.out.println("  next:     " + record.getNextReviewAt());
        System.out.println("  interval: " + record.getIntervalDays() + " days");
        return 0;
    }

    private static void printHelp() {
        System.out.println("""
                Problem Solving Tracker (run from ps/ or repo root)

                Commands:
                  -add URL [difficulty] [leetcode-number]
                  -stats
                  -due
                  -review PROBLEM_ID again|hard|good|easy
                  -regen
                  -submit     Sync metadata, update README + charts (no tests)
                  -help

                Shell shortcuts (from ps/):
                  .\\ps.ps1 today | add | due | done
                """);
    }

    private static void printRegenSummary(TrackerService service) {
        System.out.println("Updated:");
        System.out.println("  tracker/problems.json");
        System.out.println("  README.md (stats tables)");
        System.out.println("  docs/difficulty-chart.svg");
        System.out.println("  docs/platform-chart.svg");
        System.out.println("  docs/activity-chart.svg");
    }

    private static void printStatsBrief(StatsCalculator.Stats stats) {
        System.out.println();
        System.out.println("=== Stats ===");
        System.out.println("Total: " + stats.total()
                + "  (Easy " + stats.byDifficulty().get(EASY)
                + ", Medium " + stats.byDifficulty().get(MEDIUM)
                + ", Hard " + stats.byDifficulty().get(HARD) + ")");
    }
}
