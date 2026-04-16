package org.eclipse.jetty.format.rule;

import org.eclipse.jetty.format.SuppressionTracker;

/**
 * A formatting rule that can auto-fix violations.
 * <p>
 * Format rules operate on source text and return modified text.
 * They must be idempotent: {@code format(format(x)) == format(x)}.
 */
public interface FormatRule
{
    /**
     * @return the rule name (e.g., "LeftCurly", "WhitespaceAfter")
     */
    String name();

    /**
     * Apply formatting to the given source code.
     *
     * @param source the Java source code
     * @param suppressions suppression tracker for this source
     * @return the formatted source, or the same string if no changes needed
     */
    String format(String source, SuppressionTracker suppressions);
}
