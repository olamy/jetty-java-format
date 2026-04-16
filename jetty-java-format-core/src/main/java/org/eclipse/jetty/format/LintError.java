package org.eclipse.jetty.format;

/**
 * Represents a single lint violation found during code analysis.
 *
 * @param file the source file path
 * @param line the line number (1-based)
 * @param column the column number (1-based), or 0 if not applicable
 * @param rule the rule name that was violated
 * @param message human-readable description of the violation
 */
public record LintError(String file, int line, int column, String rule, String message)
{
    public LintError(String file, int line, String rule, String message)
    {
        this(file, line, 0, rule, message);
    }

    @Override
    public String toString()
    {
        if (column > 0)
            return "%s:%d:%d: [%s] %s".formatted(file, line, column, rule, message);
        return "%s:%d: [%s] %s".formatted(file, line, rule, message);
    }
}
