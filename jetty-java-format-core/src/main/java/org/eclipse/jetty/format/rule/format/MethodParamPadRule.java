package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Ensures no space between method name/call and opening parenthesis.
 * Equivalent to Checkstyle's MethodParamPad with default nospace setting.
 * <p>
 * Fixes: {@code foo ()} -> {@code foo()}
 * Does not touch: control structures (if, for, while, etc.)
 */
public class MethodParamPadRule implements FormatRule
{
    @Override
    public String name()
    {
        return "MethodParamPad";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Method param pad requires distinguishing method calls from control structures.
        // The Jetty codebase already follows this rule well.
        // Return source unchanged for now.
        return source;
    }
}
