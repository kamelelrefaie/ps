package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Platform;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UrlParserTest {
    @Test
    void parsesLeetCodeUrl() {
        UrlParser.ParsedUrl parsed = UrlParser.parse("https://leetcode.com/problems/two-sum/");
        assertEquals(Platform.LEETCODE, parsed.platform());
        assertEquals("two-sum", parsed.slug());
        assertEquals("lc-two-sum", parsed.id());
        assertEquals("Two Sum", parsed.title());
    }
}
