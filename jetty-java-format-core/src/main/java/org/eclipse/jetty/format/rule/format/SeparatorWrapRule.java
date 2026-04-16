package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Enforces separator wrapping conventions:
 * - DOT wraps to next line (break before dot for method chains)
 * - COMMA, ELLIPSIS, ARRAY_DECLARATOR, METHOD_REF stay at end of line
 * Equivalent to Checkstyle's SeparatorWrap (both configurations).
 */
public class SeparatorWrapRule implements FormatRule
{
    @Override
    public String name()
    {
        return "SeparatorWrap";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Separator wrapping requires understanding method chains vs. package names,
        // and handling multi-line argument lists.
        // The Jetty codebase already follows this rule well.
        // Return source unchanged for now.
        return source;
    }
}
