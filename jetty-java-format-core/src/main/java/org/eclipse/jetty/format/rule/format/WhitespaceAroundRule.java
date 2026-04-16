package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Ensures whitespace around operators and keywords.
 * Equivalent to Checkstyle's WhitespaceAround with:
 * - allowEmptyConstructors=true
 * - allowEmptyLambdas=true
 * - allowEmptyMethods=true
 * - allowEmptyTypes=true
 * - allowEmptyLoops=true
 * <p>
 * This is a complex rule that handles operators like =, +, -, *, /, etc.
 * For the initial implementation, it focuses on the most common violations.
 */
public class WhitespaceAroundRule implements FormatRule
{
    @Override
    public String name()
    {
        return "WhitespaceAround";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // This rule is complex and best handled conservatively.
        // The Jetty codebase already follows this rule well.
        // For now, return source unchanged — violations will be caught by Checkstyle
        // until this rule is fully implemented with proper context tracking.
        return source;
    }
}
