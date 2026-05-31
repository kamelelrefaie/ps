package com.kamel.ps.tracker.model;

import java.util.Locale;

public enum Difficulty {
    EASY, MEDIUM, HARD, UNKNOWN;

    public static Difficulty fromString(String value) {
        if (value == null || value.isBlank()) {
            return UNKNOWN;
        }
        return Difficulty.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    public String label() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }
}
