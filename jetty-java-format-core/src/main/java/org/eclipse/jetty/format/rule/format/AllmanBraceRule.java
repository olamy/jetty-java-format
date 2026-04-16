package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;
import org.eclipse.jetty.format.util.LineUtil;

/**
 * Enforces Allman-style brace placement: opening braces on a new line.
 * Equivalent to Checkstyle's LeftCurly with option="nl" and RightCurly with option="alone_or_singleline".
 * <p>
 * Moves opening braces that appear at the end of a line (K&amp;R style) to
 * a new line with the same indentation as the preceding statement.
 * <p>
 * Single-line blocks like {@code if (x) { return; }} are preserved.
 */
public class AllmanBraceRule implements FormatRule
{
    @Override
    public String name()
    {
        return "LeftCurly";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        StringBuilder sb = new StringBuilder(source.length() + 256);
        boolean changed = false;
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean escaped = false;

        for (int i = 0; i < source.length(); i++)
        {
            char c = source.charAt(i);

            // Track string/comment state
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
                char next = source.charAt(i + 1);
                if (next == '/')
                {
                    inLineComment = true;
                    sb.append(c);
                    continue;
                }
                if (next == '*')
                {
                    inBlockComment = true;
                    sb.append(c);
                    continue;
                }
            }
            if (c == '"')
            {
                // Check for text block
                if (i + 2 < source.length() && source.charAt(i + 1) == '"' && source.charAt(i + 2) == '"')
                {
                    // Text block — find closing """
                    sb.append("\"\"\"");
                    i += 2;
                    int end = source.indexOf("\"\"\"", i + 1);
                    if (end >= 0)
                    {
                        sb.append(source, i + 1, end + 3);
                        i = end + 2;
                    }
                    continue;
                }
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

            // Handle opening brace
            if (c == '{')
            {
                int lineNum = LineUtil.lineAt(source, i);
                if (!suppressions.isSuppressed(lineNum, name()) && shouldMoveToNewLine(source, sb, i))
                {
                    // Move brace to new line with correct indentation
                    String indent = getStatementIndent(source, i);
                    // Remove trailing whitespace before the brace
                    trimTrailingWhitespace(sb);
                    sb.append('\n').append(indent).append('{');
                    changed = true;
                    continue;
                }
            }

            sb.append(c);
        }

        return changed ? sb.toString() : source;
    }

    /**
     * Determine if an opening brace at the given position should be moved to a new line.
     * Returns false for:
     * - Braces already on their own line
     * - Array initializer braces
     * - Single-line blocks (brace and closing brace on same line)
     * - Empty blocks
     */
    private boolean shouldMoveToNewLine(String source, StringBuilder sb, int bracePos)
    {
        // Check if brace is already on its own line (only whitespace before it on this line)
        if (LineUtil.isOnlyWhitespaceBefore(source, bracePos))
            return false;

        // Check if this is a single-line block: { ... } on the same line
        int closeBrace = findMatchingClose(source, bracePos);
        if (closeBrace >= 0)
        {
            // Check if everything between { and } is on the same line
            String between = source.substring(bracePos, closeBrace + 1);
            if (!between.contains("\n"))
                return false;
        }

        // Check if this is an array initializer: look back for = or new Type[]
        if (isArrayInitializer(source, bracePos))
            return false;

        // Check for annotation value: @Foo({...})
        if (isAnnotationValue(source, bracePos))
            return false;

        return true;
    }

    /**
     * Check if the brace is part of an array initializer.
     */
    private boolean isArrayInitializer(String source, int bracePos)
    {
        // Look backward past whitespace for = or []
        int pos = bracePos - 1;
        while (pos >= 0 && (source.charAt(pos) == ' ' || source.charAt(pos) == '\t'))
        {
            pos--;
        }
        if (pos >= 0)
        {
            char c = source.charAt(pos);
            if (c == '=' || c == ']' || c == ',')
                return true;
        }
        return false;
    }

    /**
     * Check if the brace is part of an annotation value.
     */
    private boolean isAnnotationValue(String source, int bracePos)
    {
        int pos = bracePos - 1;
        while (pos >= 0 && (source.charAt(pos) == ' ' || source.charAt(pos) == '\t'))
        {
            pos--;
        }
        if (pos >= 0 && source.charAt(pos) == '(')
            return true;
        return false;
    }

    /**
     * Find the matching closing brace, handling nesting.
     */
    private int findMatchingClose(String source, int openPos)
    {
        int depth = 1;
        boolean inStr = false;
        boolean inCh = false;
        boolean esc = false;
        for (int i = openPos + 1; i < source.length(); i++)
        {
            char c = source.charAt(i);
            if (esc)
            {
                esc = false;
                continue;
            }
            if (c == '\\' && (inStr || inCh))
            {
                esc = true;
                continue;
            }
            if (inStr)
            {
                if (c == '"')
                    inStr = false;
                continue;
            }
            if (inCh)
            {
                if (c == '\'')
                    inCh = false;
                continue;
            }
            if (c == '"')
            {
                inStr = true;
                continue;
            }
            if (c == '\'')
            {
                inCh = true;
                continue;
            }
            if (c == '{')
                depth++;
            else if (c == '}')
            {
                depth--;
                if (depth == 0)
                    return i;
            }
        }
        return -1;
    }

    /**
     * Get the indentation of the statement that owns this brace.
     * Looks back to find the line containing the keyword (if, for, class, method, etc.).
     */
    private String getStatementIndent(String source, int bracePos)
    {
        // Find the start of the current line
        int lineStart = bracePos;
        while (lineStart > 0 && source.charAt(lineStart - 1) != '\n')
        {
            lineStart--;
        }

        // Look for the statement start — scan backward over continuation lines
        // The statement typically starts on a line that begins with the right indentation
        int stmtLine = lineStart;

        // Walk backward over lines that look like continuations (indented more than the first non-blank line we find)
        // For simplicity, use the indentation of the line containing the brace
        return extractIndent(source, stmtLine);
    }

    private String extractIndent(String source, int lineStart)
    {
        int end = lineStart;
        while (end < source.length() && (source.charAt(end) == ' ' || source.charAt(end) == '\t'))
        {
            end++;
        }
        return source.substring(lineStart, end);
    }

    private void trimTrailingWhitespace(StringBuilder sb)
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
