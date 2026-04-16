package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures import and package statements do not wrap across multiple lines.
 * Equivalent to Checkstyle's NoLineWrap for PACKAGE_DEF and IMPORT.
 */
public class NoLineWrapRule implements LintRule
{
    // Match import or package lines; a wrapped statement would have the semicolon on a different line
    private static final Pattern IMPORT_START = Pattern.compile(
        "^\\s*import\\s+", Pattern.MULTILINE);
    private static final Pattern PACKAGE_START = Pattern.compile(
        "^\\s*package\\s+", Pattern.MULTILINE);

    @Override
    public String name()
    {
        return "NoLineWrap";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        List<LintError> errors = new ArrayList<>();
        String[] lines = source.split("\n", -1);

        for (int i = 0; i < lines.length; i++)
        {
            String line = lines[i];
            int lineNum = i + 1;

            if (suppressions.isSuppressed(lineNum, name()))
                continue;

            String trimmed = line.trim();

            // Check if this is a package or import statement that wraps
            if (trimmed.startsWith("package ") || trimmed.startsWith("import "))
            {
                // The statement should end with a semicolon on the same line
                if (!trimmed.endsWith(";"))
                {
                    errors.add(new LintError(filename, lineNum, name(),
                        "%s statement must not be line-wrapped"
                            .formatted(trimmed.startsWith("package") ? "Package" : "Import")));
                }
            }
        }
        return errors;
    }
}
