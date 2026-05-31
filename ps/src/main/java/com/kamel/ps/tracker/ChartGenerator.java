package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;
import com.kamel.ps.tracker.model.ProblemRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class ChartGenerator {
    private ChartGenerator() {
    }

    public static void generateAll(Path docsDir, StatsCalculator.Stats stats, List<ProblemRecord> problems)
            throws IOException {
        Files.createDirectories(docsDir);
        Files.writeString(docsDir.resolve("difficulty-chart.svg"),
                difficultyBarChart(stats), StandardCharsets.UTF_8);
        Files.writeString(docsDir.resolve("platform-chart.svg"),
                platformPieChart(stats), StandardCharsets.UTF_8);
        Files.writeString(docsDir.resolve("activity-chart.svg"),
                activityLineChart(problems), StandardCharsets.UTF_8);
    }

    private static String difficultyBarChart(StatsCalculator.Stats stats) {
        int easy = stats.byDifficulty().getOrDefault(Difficulty.EASY, 0);
        int medium = stats.byDifficulty().getOrDefault(Difficulty.MEDIUM, 0);
        int hard = stats.byDifficulty().getOrDefault(Difficulty.HARD, 0);
        int max = Math.max(1, Math.max(easy, Math.max(medium, hard)));
        int scale = 180 / max;

        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="420" height="260" viewBox="0 0 420 260">
                  <text x="210" y="24" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" font-weight="bold">Solved by Difficulty</text>
                  %s
                  %s
                  %s
                  <text x="90" y="235" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="12">Easy (%d)</text>
                  <text x="210" y="235" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="12">Medium (%d)</text>
                  <text x="330" y="235" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="12">Hard (%d)</text>
                </svg>
                """.formatted(
                bar(60, easy * scale, easy, "#4caf50"),
                bar(180, medium * scale, medium, "#ff9800"),
                bar(300, hard * scale, hard, "#f44336"),
                easy, medium, hard);
    }

    private static String bar(int x, int height, int value, String color) {
        int y = 200 - height;
        return """
                  <rect x="%d" y="%d" width="60" height="%d" fill="%s" rx="4"/>
                  <text x="%d" y="%d" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="13">%d</text>
                """.formatted(x, y, height, color, x + 30, y - 8, value);
    }

    private static String platformPieChart(StatsCalculator.Stats stats) {
        int lc = stats.byPlatform().getOrDefault(Platform.LEETCODE, 0);
        int cf = stats.byPlatform().getOrDefault(Platform.CODEFORCES, 0);
        int other = stats.byPlatform().getOrDefault(Platform.OTHER, 0);
        int total = Math.max(1, lc + cf + other);
        double lcAngle = 360.0 * lc / total;
        double cfAngle = 360.0 * cf / total;

        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="420" height="260" viewBox="0 0 420 260">
                  <text x="210" y="24" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" font-weight="bold">Solved by Platform</text>
                  <circle cx="150" cy="130" r="70" fill="#e0e0e0"/>
                  <path d="M150,60 A70,70 0 %s,1 %s,%s L150,130 Z" fill="#2196f3"/>
                  <path d="M150,60 A70,70 0 %s,1 %s,%s L150,130 Z" fill="#9c27b0"/>
                  <text x="260" y="110" font-family="Segoe UI, sans-serif" font-size="13">LeetCode: %d</text>
                  <text x="260" y="130" font-family="Segoe UI, sans-serif" font-size="13">Codeforces: %d</text>
                  <text x="260" y="150" font-family="Segoe UI, sans-serif" font-size="13">Other: %d</text>
                </svg>
                """.formatted(
                lcAngle > 180 ? 1 : 0, polarX(150, 130, 70, lcAngle), polarY(150, 130, 70, lcAngle),
                cfAngle > 180 ? 1 : 0, polarX(150, 130, 70, lcAngle + cfAngle), polarY(150, 130, 70, lcAngle + cfAngle),
                lc, cf, other);
    }

    private static double polarX(double cx, double cy, double r, double angleDeg) {
        double rad = Math.toRadians(angleDeg - 90);
        return cx + r * Math.cos(rad);
    }

    private static double polarY(double cx, double cy, double r, double angleDeg) {
        double rad = Math.toRadians(angleDeg - 90);
        return cy + r * Math.sin(rad);
    }

    private static String activityLineChart(List<ProblemRecord> problems) {
        LocalDate today = LocalDate.now();
        Map<LocalDate, Integer> counts = new TreeMap<>();
        for (int i = 29; i >= 0; i--) {
            counts.put(today.minusDays(i), 0);
        }
        for (ProblemRecord p : problems) {
            if (p.getSolvedAt() != null && counts.containsKey(p.getSolvedAt())) {
                counts.merge(p.getSolvedAt(), 1, Integer::sum);
            }
        }

        int max = counts.values().stream().max(Integer::compareTo).orElse(1);
        StringBuilder points = new StringBuilder();
        int i = 0;
        for (Map.Entry<LocalDate, Integer> e : counts.entrySet()) {
            int x = 40 + i * 12;
            int y = 200 - (int) (150.0 * e.getValue() / max);
            if (!points.isEmpty()) {
                points.append(' ');
            }
            points.append(x).append(',').append(y);
            i++;
        }

        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="420" height="260" viewBox="0 0 420 260">
                  <text x="210" y="24" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" font-weight="bold">Last 30 Days Activity</text>
                  <polyline fill="none" stroke="#1976d2" stroke-width="2" points="%s"/>
                  <text x="210" y="245" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="11">Problems solved per day</text>
                </svg>
                """.formatted(points);
    }
}
