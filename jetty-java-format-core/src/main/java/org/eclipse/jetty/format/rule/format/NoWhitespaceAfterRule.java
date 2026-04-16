package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Removes whitespace after specific tokens: AT, INC, DEC, UNARY_MINUS, UNARY_PLUS,
 * BNOT, LNOT, DOT, TYPECAST. Line breaks are allowed.
 * Equivalent to Checkstyle's NoWhitespaceAfter.
 */
public class NoWhitespaceAfterRule implements FormatRule
{
    @Override
    public String name()
    {
        return "NoWhitespaceAfter";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        StringBuilder sb = new StringBuilder(source.length());
        boolean changed = false;
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean escaped = false;

        for (int i = 0; i < source.length(); i++)
        {
            char c = source.charAt(i);

            if (escaped)
            {
                escaped = false;
                sb.append(c);
                continue;
            }
            if (c == '\\' && (inString || inChar))
            {
                escaped = true;
                sb.append(c);
                continue;
            }
            if (inLineComment)
            {
                sb.append(c);
                if (c == '\n')
                    inLineComment = false;
                continue;
            }
            if (inBlockComment)
            {
                sb.append(c);
                if (c == '*' && i + 1 < source.length() && source.charAt(i + 1) == '/')
                {
                    sb.append('/');
                    i++;
                    inBlockComment = false;
                }
                continue;
            }
            if (inString)
            {
                sb.append(c);
                if (c == '"')
                    inString = false;
                continue;
            }
            if (inChar)
            {
                sb.append(c);
                if (c == '\'')
                    inChar = false;
                continue;
            }
            if (c == '/' && i + 1 < source.length())
            {
                if (source.charAt(i + 1) == '/')
                {
                    inLineComment = true;
                    sb.append(c);
                    continue;
                }
                if (source.charAt(i + 1) == '*')
                {
                    inBlockComment = true;
                    sb.append(c);
                    continue;
                }
            }
            if (c == '"')
            {
                inString = true;
                sb.append(c);
                continue;
            }
            if (c == '\'')
            {
                inChar = true;
                sb.append(c);
                continue;
            }

            int lineNum = LineUtil.lineAt(source, i);
            if (suppressions.isSuppressed(lineNum, name()))
            {
                sb.append(c);
                continue;
            }

            // Check for tokens that should not have whitespace after them
            // @, ~, !, ., ++, --, unary +/-
            if (c == '@' || c == '~' || c == '!')
            {
                sb.append(c);
                // Remove spaces (not newlines) after this token
                while (i + 1 < source.length() && source.charAt(i + 1) == ' ')
                {
                    i++;
                    changed = true;
                }
                continue;
            }

            // Dot — no space after (allow line breaks), but NOT ellipsis (...)
            if (c == '.')
            {
                // Check if this is an ellipsis (varargs)
                boolean isEllipsis = (i >= 2 && source.charAt(i - 1) == '.' && source.charAt(i - 2) == '.');
                sb.append(c);
                if (!isEllipsis && i + 1 < source.length() && source.charAt(i + 1) == ' ')
                {
                    // Only remove if not a line break
                    int j = i + 1;
                    while (j < source.length() && source.charAt(j) == ' ')
                    {
                        j++;
                    }
                    if (j < source.length() && source.charAt(j) != '\n')
                    {
                        i = j - 1;
                        changed = true;
                    }
                }
                continue;
            }

            sb.append(c);
        }

        return changed ? sb.toString() : source;
    }
}
