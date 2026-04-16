package org.eclipse.jetty.format.rule;

import java.util.List;

import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;

/**
 * A lint rule that reports violations but does not auto-fix them.
 * <p>
 * Lint rules analyze source code and return a list of violations.
 */
public interface LintRule
{
    /**
     * @return the rule name (e.g., "MemberName", "EmptyCatchBlock")
     */
    String name();

    /**
     * Analyze the given source code for violations.
     *
     * @param source the Java source code
     * @param filename the source file name (for OuterTypeFilename checks)
     * @param suppressions suppression tracker for this source
     * @return list of violations found, empty if none
     */
    List<LintError> lint(String source, String filename, SuppressionTracker suppressions);
}
