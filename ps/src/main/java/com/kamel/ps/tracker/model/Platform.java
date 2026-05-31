package com.kamel.ps.tracker.model;

import java.util.Locale;

public enum Platform {
    LEETCODE, CODEFORCES, OTHER;

    public static Platform fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        return Platform.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    public String label() {
        if (this == CODEFORCES) {
            return "Codeforces";
        }
        if (this == LEETCODE) {
            return "LeetCode";
        }
        return "Other";
    }
}
