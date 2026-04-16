package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Ensures long literal values use uppercase 'L' not lowercase 'l'.
 * Lowercase 'l' is easily confused with digit '1'.
 * Equivalent to Checkstyle's UpperEll.
 */
public class UpperEllRule implements LintRule
{
    // Match a numeric literal ending with lowercase 'l' (not inside a string/comment)
    // The pattern looks for digit(s) followed by lowercase l, excluding hex prefix confusion
    private static final Pattern LOWER_ELL = Pattern.compile(
        "\\b(0[xX][0-9a-fA-F_]+|[0-9][0-9_]*)l\\b");

    @Override
    public String name()
    {
        return "UpperEll";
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
            // Strip strings and comments for safe matching
            String stripped = stripLiteralsAndComments(line);
            Matcher matcher = LOWER_ELL.matcher(stripped);
            while (matcher.find())
            {
                errors.add(new LintError(filename, lineNum, matcher.start() + 1, name(),
                    "Long literal '%s' should use uppercase 'L' instead of lowercase 'l'"
                        .formatted(matcher.group())));
            }
        }
        return errors;
    }

    /**
     * Replace string/char literals and comments with spaces to avoid false matches.
     */
    private String stripLiteralsAndComments(String line)
    {
        StringBuilder sb = new StringBuilder(line.length());
        boolean inString = false;
        boolean inChar = false;
        boolean escaped = false;

        for (int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);

            if (escaped)
            {
                escaped = false;
                sb.append(' ');
                continue;
            }

            if (c == '\\' && (inString || inChar))
            {
                escaped = true;
                sb.append(' ');
                continue;
            }

            if (inString)
            {
                if (c == '"')
                    inString = false;
                sb.append(' ');
                continue;
            }
            if (inChar)
            {
                if (c == '\'')
                    inChar = false;
                sb.append(' ');
                continue;
            }

            if (c == '"')
            {
                inString = true;
                sb.append(' ');
                continue;
            }
            if (c == '\'')
            {
                inChar = true;
                sb.append(' ');
                continue;
            }

            // Line comment — blank rest of line
            if (c == '/' && i + 1 < line.length() && line.charAt(i + 1) == '/')
            {
                for (int j = i; j < line.length(); j++)
                    sb.append(' ');
                break;
            }

            sb.append(c);
        }
        return sb.toString();
    }
}
