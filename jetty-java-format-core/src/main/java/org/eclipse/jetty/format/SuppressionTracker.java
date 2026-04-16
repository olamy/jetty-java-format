package org.eclipse.jetty.format;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tracks suppression comments in source code.
 * <p>
 * Supports two suppression styles:
 * <ul>
 *   <li>{@code // @checkstyle-disable-check : <Name>} / {@code // @checkstyle-enable-check : <Name>} — per-rule suppression (backward compat)</li>
 *   <li>{@code // @formatter:off} / {@code // @formatter:on} — blanket suppression for all rules</li>
 * </ul>
 * Rule names accept both bare form ({@code LeftCurly}) and Check-suffixed form ({@code LeftCurlyCheck}).
 */
public class SuppressionTracker
{
    private static final Pattern DISABLE_PATTERN = Pattern.compile(
        "//\\s*@checkstyle-disable-check\\s*:\\s*([\\w|]+)");
    private static final Pattern ENABLE_PATTERN = Pattern.compile(
        "//\\s*@checkstyle-enable-check\\s*:\\s*([\\w|]+)");
    private static final Pattern FORMATTER_OFF = Pattern.compile(
        "//\\s*@formatter:off");
    private static final Pattern FORMATTER_ON = Pattern.compile(
        "//\\s*@formatter:on");

    // line -> set of suppressed rule names (null means all rules suppressed)
    private final TreeMap<Integer, Set<String>> suppressedRanges = new TreeMap<>();
    private final Map<String, Integer> activeSuppressions = new HashMap<>();
    private int formatterOffLine = -1;

    // Line ranges where all formatting is off
    private final TreeMap<Integer, Integer> formatterOffRanges = new TreeMap<>();
    // Line ranges for specific rule suppressions: ruleName -> (startLine -> endLine)
    private final Map<String, TreeMap<Integer, Integer>> ruleSuppressions = new HashMap<>();

    /**
     * Parse the source and build suppression ranges.
     */
    public static SuppressionTracker parse(String source)
    {
        SuppressionTracker tracker = new SuppressionTracker();
        String[] lines = source.split("\n", -1);
        int formatterOffStart = -1;
        Map<String, Integer> ruleOffStarts = new HashMap<>();

        for (int i = 0; i < lines.length; i++)
        {
            String line = lines[i];
            int lineNum = i + 1;

            // Check @formatter:off / @formatter:on
            if (FORMATTER_OFF.matcher(line).find())
            {
                if (formatterOffStart < 0)
                    formatterOffStart = lineNum;
            }
            else if (FORMATTER_ON.matcher(line).find())
            {
                if (formatterOffStart >= 0)
                {
                    tracker.formatterOffRanges.put(formatterOffStart, lineNum);
                    formatterOffStart = -1;
                }
            }

            // Check @checkstyle-disable-check / @checkstyle-enable-check
            Matcher disableMatcher = DISABLE_PATTERN.matcher(line);
            if (disableMatcher.find())
            {
                for (String ruleName : disableMatcher.group(1).split("\\|"))
                {
                    String normalized = normalizeRuleName(ruleName.trim());
                    ruleOffStarts.put(normalized, lineNum);
                }
            }

            Matcher enableMatcher = ENABLE_PATTERN.matcher(line);
            if (enableMatcher.find())
            {
                for (String ruleName : enableMatcher.group(1).split("\\|"))
                {
                    String normalized = normalizeRuleName(ruleName.trim());
                    Integer startLine = ruleOffStarts.remove(normalized);
                    if (startLine != null)
                    {
                        tracker.ruleSuppressions
                            .computeIfAbsent(normalized, k -> new TreeMap<>())
                            .put(startLine, lineNum);
                    }
                }
            }
        }

        // Handle unclosed suppressions — extend to end of file
        int lastLine = lines.length;
        if (formatterOffStart >= 0)
            tracker.formatterOffRanges.put(formatterOffStart, lastLine);
        for (Map.Entry<String, Integer> entry : ruleOffStarts.entrySet())
        {
            tracker.ruleSuppressions
                .computeIfAbsent(entry.getKey(), k -> new TreeMap<>())
                .put(entry.getValue(), lastLine);
        }

        return tracker;
    }

    /**
     * Check if formatting is suppressed at the given line.
     * Returns true if either {@code @formatter:off} is active or
     * the specific rule is suppressed via {@code @checkstyle-disable-check}.
     */
    public boolean isSuppressed(int line, String ruleName)
    {
        // Check blanket formatter off
        Map.Entry<Integer, Integer> formatterEntry = formatterOffRanges.floorEntry(line);
        if (formatterEntry != null && line <= formatterEntry.getValue())
            return true;

        // Check rule-specific suppression
        String normalized = normalizeRuleName(ruleName);
        TreeMap<Integer, Integer> ranges = ruleSuppressions.get(normalized);
        if (ranges != null)
        {
            Map.Entry<Integer, Integer> ruleEntry = ranges.floorEntry(line);
            if (ruleEntry != null && line <= ruleEntry.getValue())
                return true;
        }

        return false;
    }

    /**
     * Check if any formatting is suppressed at the given line (blanket check).
     */
    public boolean isFormattingSuppressed(int line)
    {
        Map.Entry<Integer, Integer> entry = formatterOffRanges.floorEntry(line);
        return entry != null && line <= entry.getValue();
    }

    /**
     * Normalize rule name: strip "Check" suffix for matching.
     */
    static String normalizeRuleName(String name)
    {
        if (name.endsWith("Check"))
            return name.substring(0, name.length() - 5);
        return name;
    }
}
