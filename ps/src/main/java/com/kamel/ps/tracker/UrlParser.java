package com.kamel.ps.tracker;

import com.kamel.ps.tracker.model.Difficulty;
import com.kamel.ps.tracker.model.Platform;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UrlParser {
    private static final Pattern LEETCODE = Pattern.compile(
            "leetcode\\.com/problems/([a-z0-9-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern CODEFORCES = Pattern.compile(
            "codeforces\\.com/(?:contest/(\\d+)|problemset)/problem/(\\d+|[A-Z]+)/([A-Z0-9]+)",
            Pattern.CASE_INSENSITIVE);

    public record ParsedUrl(Platform platform, String slug, String title, String id) {
    }

    private UrlParser() {
    }

    public static ParsedUrl parse(String url) {
        String normalized = url.trim();
        Matcher lc = LEETCODE.matcher(normalized);
        if (lc.find()) {
            String slug = lc.group(1).toLowerCase(Locale.ROOT);
            return new ParsedUrl(Platform.LEETCODE, slug, slugToTitle(slug), "lc-" + slug);
        }
        Matcher cf = CODEFORCES.matcher(normalized);
        if (cf.find()) {
            String contest = cf.group(1);
            String setNum = cf.group(2);
            String index = cf.group(3).toUpperCase(Locale.ROOT);
            String idPart = contest != null ? contest + index : setNum + index;
            String slug = "cf-" + idPart.toLowerCase(Locale.ROOT);
            String title = "Codeforces " + (contest != null ? contest : setNum) + index;
            return new ParsedUrl(Platform.CODEFORCES, slug, title, slug);
        }
        try {
            URI uri = URI.create(normalized);
            String host = uri.getHost() != null ? uri.getHost() : "other";
            String slug = host.replace(".", "-") + "-" + System.currentTimeMillis();
            return new ParsedUrl(Platform.OTHER, slug, slugToTitle(slug), "other-" + slug);
        } catch (Exception e) {
            String slug = "custom-" + System.currentTimeMillis();
            return new ParsedUrl(Platform.OTHER, slug, "Custom Problem", slug);
        }
    }

    public static String slugToTitle(String slug) {
        String[] parts = slug.replace('_', '-').split("-");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return sb.toString();
    }

    public static String buildFolderName(String numericPrefix, String slug) {
        String safe = slug.replaceAll("[^a-z0-9-]", "-").toLowerCase(Locale.ROOT);
        if (numericPrefix != null && !numericPrefix.isBlank()) {
            return String.format("%04d-%s", Integer.parseInt(numericPrefix), safe);
        }
        return safe;
    }

    public static Difficulty parseDifficultyArg(String arg) {
        if (arg == null || arg.isBlank()) {
            return Difficulty.UNKNOWN;
        }
        return Difficulty.fromString(arg);
    }
}
