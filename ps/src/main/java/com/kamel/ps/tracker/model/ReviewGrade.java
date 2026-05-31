package com.kamel.ps.tracker.model;

import java.util.Locale;

public enum ReviewGrade {
    AGAIN, HARD, GOOD, EASY;

    public static ReviewGrade fromString(String value) {
        return ReviewGrade.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
