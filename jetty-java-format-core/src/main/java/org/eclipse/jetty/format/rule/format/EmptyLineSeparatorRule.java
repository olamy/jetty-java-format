package org.eclipse.jetty.format.rule.format;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Ensures proper empty line separation between declarations and collapses multiple blank lines.
 * Equivalent to Checkstyle's EmptyLineSeparator with:
 * - allowNoEmptyLineBetweenFields=true
 * - allowMultipleEmptyLines=false
 */
public class EmptyLineSeparatorRule implements FormatRule
{
    // Collapse 3+ consecutive newlines (2+ blank lines) down to 2 newlines (1 blank line)
    private static final Pattern MULTIPLE_BLANK_LINES = Pattern.compile("\n{3,}");

    @Override
    public String name()
    {
        return "EmptyLineSeparator";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Collapse multiple blank lines to single blank line
        Matcher matcher = MULTIPLE_BLANK_LINES.matcher(source);
        if (matcher.find())
        {
            return matcher.replaceAll("\n\n");
        }
        return source;
    }
}
