package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.ProblemRecord;
import com.kamel.ps.tracker.model.ReviewGrade;

import java.time.LocalDate;

/**
 * SM-2 inspired spaced repetition for algorithm problem review.
 */
public final class SpacedRepetition {
    private static final double MIN_EASE = 1.3;

    private SpacedRepetition() {
    }

    public static void initializeNewProblem(ProblemRecord problem, LocalDate today) {
        problem.setEaseFactor(2.5);
        problem.setIntervalDays(1);
        problem.setReviewCount(0);
        problem.setConfidence(1);
        problem.setLastReviewedAt(null);
        problem.setNextReviewAt(today.plusDays(1));
    }

    public static void applyReview(ProblemRecord problem, ReviewGrade grade, LocalDate today) {
        problem.setLastReviewedAt(today);
        problem.setReviewCount(problem.getReviewCount() + 1);

        double ease = problem.getEaseFactor();
        int interval = problem.getIntervalDays();

        switch (grade) {
            case AGAIN -> {
                interval = 1;
                ease = Math.max(MIN_EASE, ease - 0.2);
                problem.setConfidence(Math.max(1, problem.getConfidence() - 1));
            }
            case HARD -> {
                interval = Math.max(1, (int) Math.round(interval * 1.2));
                ease = Math.max(MIN_EASE, ease - 0.15);
                problem.setConfidence(Math.min(5, problem.getConfidence()));
            }
            case GOOD -> {
                if (problem.getReviewCount() <= 1) {
                    interval = 3;
                } else if (problem.getReviewCount() == 2) {
                    interval = 7;
                } else {
                    interval = (int) Math.round(interval * ease);
                }
                problem.setConfidence(Math.min(5, problem.getConfidence() + 1));
            }
            case EASY -> {
                if (problem.getReviewCount() <= 1) {
                    interval = 4;
                } else {
                    interval = (int) Math.round(interval * ease * 1.3);
                }
                ease = ease + 0.15;
                problem.setConfidence(Math.min(5, problem.getConfidence() + 1));
            }
            default -> throw new IllegalArgumentException("Unknown grade: " + grade);
        }

        problem.setEaseFactor(ease);
        problem.setIntervalDays(interval);
        problem.setNextReviewAt(today.plusDays(interval));
    }
}
