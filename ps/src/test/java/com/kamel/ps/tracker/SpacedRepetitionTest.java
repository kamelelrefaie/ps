package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.ProblemRecord;
import com.kamel.ps.tracker.model.ReviewGrade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpacedRepetitionTest {
    @Test
    void newProblemSchedulesReviewTomorrow() {
        ProblemRecord record = new ProblemRecord();
        LocalDate today = LocalDate.of(2026, 5, 31);
        SpacedRepetition.initializeNewProblem(record, today);
        assertEquals(today.plusDays(1), record.getNextReviewAt());
    }

    @Test
    void goodReviewIncreasesInterval() {
        ProblemRecord record = new ProblemRecord();
        LocalDate today = LocalDate.of(2026, 5, 31);
        SpacedRepetition.initializeNewProblem(record, today);
        SpacedRepetition.applyReview(record, ReviewGrade.GOOD, today);
        assertTrue(record.getIntervalDays() >= 3);
        assertEquals(today.plusDays(record.getIntervalDays()), record.getNextReviewAt());
    }
}
