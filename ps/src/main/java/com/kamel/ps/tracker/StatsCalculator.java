package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;
import com.kamel.ps.tracker.model.ProblemRecord;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class StatsCalculator {
    public record Stats(
            int total,
            Map<Difficulty, Integer> byDifficulty,
            Map<Platform, Integer> byPlatform,
            int dueToday,
            int solvedToday,
            int solvedThisWeek,
            List<ProblemRecord> recent,
            List<ProblemRecord> due
    ) {
    }

    private StatsCalculator() {
    }

    public static Stats compute(List<ProblemRecord> problems, LocalDate today) {
        Map<Difficulty, Integer> byDiff = new EnumMap<>(Difficulty.class);
        Map<Platform, Integer> byPlatform = new EnumMap<>(Platform.class);
        for (Difficulty d : Difficulty.values()) {
            byDiff.put(d, 0);
        }
        for (Platform p : Platform.values()) {
            byPlatform.put(p, 0);
        }

        int solvedToday = 0;
        int solvedWeek = 0;
        int due = 0;
        LocalDate weekStart = today.minusDays(6);

        for (ProblemRecord pr : problems) {
            byDiff.merge(pr.getDifficulty(), 1, Integer::sum);
            byPlatform.merge(pr.getPlatform(), 1, Integer::sum);
            if (pr.getSolvedAt() != null) {
                if (pr.getSolvedAt().equals(today)) {
                    solvedToday++;
                }
                if (!pr.getSolvedAt().isBefore(weekStart)) {
                    solvedWeek++;
                }
            }
            if (pr.isDue(today)) {
                due++;
            }
        }

        List<ProblemRecord> recent = problems.stream()
                .sorted((a, b) -> {
                    if (a.getSolvedAt() == null) {
                        return 1;
                    }
                    if (b.getSolvedAt() == null) {
                        return -1;
                    }
                    return b.getSolvedAt().compareTo(a.getSolvedAt());
                })
                .limit(10)
                .toList();

        List<ProblemRecord> dueList = problems.stream()
                .filter(p -> p.isDue(today))
                .sorted((a, b) -> {
                    if (a.getNextReviewAt() == null) {
                        return 1;
                    }
                    if (b.getNextReviewAt() == null) {
                        return -1;
                    }
                    return a.getNextReviewAt().compareTo(b.getNextReviewAt());
                })
                .toList();

        return new Stats(problems.size(), byDiff, byPlatform, due, solvedToday, solvedWeek, recent, dueList);
    }
}
