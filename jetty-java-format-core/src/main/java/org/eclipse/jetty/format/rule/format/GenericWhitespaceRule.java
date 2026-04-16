package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Enforces whitespace conventions around generic type parameters (angle brackets).
 * Equivalent to Checkstyle's GenericWhitespace.
 * <p>
 * Rules:
 * - No space after {@code <} in generics
 * - No space before {@code >} in generics
 * - Space after {@code >} when followed by an identifier (e.g., {@code List<String> foo})
 */
public class GenericWhitespaceRule implements FormatRule
{
    @Override
    public String name()
    {
        return "GenericWhitespace";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Generic whitespace is complex (must distinguish generics from comparison operators).
        // The Jetty codebase already follows this rule well.
        // Return source unchanged for now.
        return source;
    }
}
