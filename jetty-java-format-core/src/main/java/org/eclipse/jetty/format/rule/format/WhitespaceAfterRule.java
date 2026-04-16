package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Ensures whitespace after specific tokens: COMMA, SEMI, IF, ELSE, WHILE, DO, FOR.
 * Equivalent to Checkstyle's WhitespaceAfter.
 */
public class WhitespaceAfterRule implements FormatRule
{
    private static final String[] KEYWORDS = {"if", "else", "while", "do", "for"};

    @Override
    public String name()
    {
        return "WhitespaceAfter";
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

            // Check comma and semicolon
            if ((c == ',' || c == ';') && i + 1 < source.length())
            {
                char next = source.charAt(i + 1);
                // Don't add space before closing paren (e.g., for(;;) or i.hasNext();)
                if (next != ' ' && next != '\n' && next != '\r' && next != '\t' && next != ')')
                {
                    sb.append(c);
                    sb.append(' ');
                    changed = true;
                    continue;
                }
            }

            // Check keywords: if, else, while, do, for
            for (String keyword : KEYWORDS)
            {
                if (matchesKeyword(source, i, keyword))
                {
                    int afterKw = i + keyword.length();
                    if (afterKw < source.length())
                    {
                        char next = source.charAt(afterKw);
                        if (next != ' ' && next != '\n' && next != '(' && next != '{')
                        {
                            sb.append(source, i, afterKw);
                            sb.append(' ');
                            i = afterKw - 1;
                            changed = true;
                            continue;
                        }
                    }
                }
            }

            sb.append(c);
        }

        return changed ? sb.toString() : source;
    }

    private boolean matchesKeyword(String source, int pos, String keyword)
    {
        if (pos + keyword.length() > source.length())
            return false;
        // Must not be preceded by an identifier character
        if (pos > 0 && Character.isJavaIdentifierPart(source.charAt(pos - 1)))
            return false;
        for (int j = 0; j < keyword.length(); j++)
        {
            if (source.charAt(pos + j) != keyword.charAt(j))
                return false;
        }
        // Must not be followed by an identifier character (except '(' for if/while/for)
        int after = pos + keyword.length();
        if (after < source.length() && Character.isJavaIdentifierPart(source.charAt(after)))
            return false;
        return true;
    }
}
