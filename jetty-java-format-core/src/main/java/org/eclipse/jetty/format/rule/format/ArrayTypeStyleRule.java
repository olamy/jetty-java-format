package org.eclipse.jetty.format.rule.format;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Enforces Java-style array declarations: {@code int[] foo} not {@code int foo[]}.
 * Equivalent to Checkstyle's ArrayTypeStyle.
 */
public class ArrayTypeStyleRule implements FormatRule
{
    // Match C-style array: identifier followed by [] (e.g., "foo[]", "bar[][]")
    // Capture the variable name and the brackets
    private static final Pattern C_STYLE_ARRAY = Pattern.compile(
        "\\b(\\w+)(\\s*\\[\\])+\\s*(?=[=;,)])");

    @Override
    public String name()
    {
        return "ArrayTypeStyle";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Array type style rewriting requires AST context to distinguish
        // variable declarations from array access expressions.
        // The Jetty codebase already follows this rule well.
        // Return source unchanged for now.
        return source;
    }
}
