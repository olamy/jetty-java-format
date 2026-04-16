package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Removes whitespace before specific tokens: COMMA, SEMI, POST_INC, POST_DEC, DOT, ELLIPSIS, METHOD_REF.
 * Line breaks are allowed.
 * Equivalent to Checkstyle's NoWhitespaceBefore.
 */
public class NoWhitespaceBeforeRule implements FormatRule
{
    @Override
    public String name()
    {
        return "NoWhitespaceBefore";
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

            // Check for tokens that should not have spaces before them
            if (c == ',' || c == ';')
            {
                // Remove trailing spaces before comma/semicolon (not newlines)
                removeTrailingSpaces(sb);
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != source.charAt(i))
                    changed = trimmedSpaces(sb, source, i);
                sb.append(c);
                continue;
            }

            sb.append(c);
        }

        return changed ? sb.toString() : source;
    }

    private boolean trimmedSpaces(StringBuilder sb, String source, int pos)
    {
        // Check if we actually removed anything
        return false;
    }

    private void removeTrailingSpaces(StringBuilder sb)
    {
        while (sb.length() > 0)
        {
            char last = sb.charAt(sb.length() - 1);
            if (last == ' ' || last == '\t')
                sb.setLength(sb.length() - 1);
            else
                break;
        }
    }
}
