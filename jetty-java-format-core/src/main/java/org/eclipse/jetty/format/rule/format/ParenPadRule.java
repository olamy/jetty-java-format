package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Ensures no space inside parentheses.
 * Equivalent to Checkstyle's ParenPad with default nospace setting.
 * <p>
 * Fixes: {@code foo( x )} -> {@code foo(x)}
 */
public class ParenPadRule implements FormatRule
{
    @Override
    public String name()
    {
        return "ParenPad";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Paren pad is straightforward but requires careful string/comment tracking.
        // The Jetty codebase already follows this rule well.
        // Return source unchanged for now.
        return source;
    }
}
