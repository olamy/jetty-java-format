package org.eclipse.jetty.format;

import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.rule.RuleRegistry;

/**
 * Main entry point for Jetty Java code formatting.
 * <p>
 * Applies all formatting rules in the correct order and returns
 * the formatted source code. The formatting is idempotent:
 * {@code format(format(x)).equals(format(x))} is always true.
 * <p>
 * Usage:
 * <pre>
 * JettyJavaFormat formatter = new JettyJavaFormat();
 * String formatted = formatter.format(source);
 * </pre>
 */
public class JettyJavaFormat
{
    private final RuleRegistry registry;

    public JettyJavaFormat()
    {
        this.registry = new RuleRegistry();
    }

    /**
     * Format the given Java source code according to Jetty conventions.
     *
     * @param source the Java source code
     * @return the formatted source, or the original string if no changes needed
     */
    public String format(String source)
    {
        if (source == null || source.isEmpty())
            return source;

        SuppressionTracker suppressions = SuppressionTracker.parse(source);
        String result = source;

        for (FormatRule rule : registry.getFormatRules())
        {
            result = rule.format(result, suppressions);
        }

        return result;
    }
}
