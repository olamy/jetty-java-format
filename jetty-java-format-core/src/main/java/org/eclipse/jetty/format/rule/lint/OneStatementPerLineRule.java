package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures there is only one statement per line.
 * Detects lines with multiple semicolons outside of for-loop headers and string literals.
 * Equivalent to Checkstyle's OneStatementPerLine.
 */
public class OneStatementPerLineRule implements LintRule
{
    @Override
    public String name()
    {
        return "OneStatementPerLine";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        List<LintError> errors = new ArrayList<>();
        String[] lines = source.split("\n", -1);

        for (int i = 0; i < lines.length; i++)
        {
            int lineNum = i + 1;
            if (suppressions.isSuppressed(lineNum, name()))
                continue;

            String line = lines[i];

            // Skip blank lines and comment-only lines
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*"))
                continue;

            // Count semicolons outside of strings, chars, and for-loop headers
            int semicolonCount = countStatementSemicolons(line);
            if (semicolonCount > 1)
            {
                errors.add(new LintError(filename, lineNum, name(),
                    "Only one statement per line allowed"));
            }
        }
        return errors;
    }

    /**
     * Count semicolons that represent statement endings (not those in for-loop headers
     * or inside string/char literals).
     */
    private int countStatementSemicolons(String line)
    {
        int count = 0;
        boolean inString = false;
        boolean inChar = false;
        boolean escaped = false;
        int parenDepth = 0;

        for (int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);

            if (escaped)
            {
                escaped = false;
                continue;
            }

            if (c == '\\' && (inString || inChar))
            {
                escaped = true;
                continue;
            }

            if (inString)
            {
                if (c == '"')
                    inString = false;
                continue;
            }

            if (inChar)
            {
                if (c == '\'')
                    inChar = false;
                continue;
            }

            // Enter string/char literal
            if (c == '"')
            {
                inString = true;
                continue;
            }
            if (c == '\'')
            {
                inChar = true;
                continue;
            }

            // Track parenthesis depth to identify for-loop headers
            if (c == '(')
                parenDepth++;
            else if (c == ')')
                parenDepth--;

            // Line comment — stop processing
            if (c == '/' && i + 1 < line.length() && line.charAt(i + 1) == '/')
                break;

            // Count semicolons only at top level (not inside for-loop parentheses)
            if (c == ';' && parenDepth <= 0)
                count++;
        }
        return count;
    }
}
