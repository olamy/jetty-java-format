package org.eclipse.jetty.format.util;

/**
 * Utilities for line-based source code manipulation.
 */
public final class LineUtil
{
    private LineUtil()
    {
    }

    /**
     * Get the line number (1-based) for the given character offset.
     */
    public static int lineAt(String source, int offset)
    {
        int line = 1;
        for (int i = 0; i < offset && i < source.length(); i++)
        {
            if (source.charAt(i) == '\n')
                line++;
        }
        return line;
    }

    /**
     * Get the column (1-based) for the given character offset.
     */
    public static int columnAt(String source, int offset)
    {
        int col = 1;
        for (int i = offset - 1; i >= 0; i--)
        {
            if (source.charAt(i) == '\n')
                break;
            col++;
        }
        return col;
    }

    /**
     * Get the start offset of the given line (1-based).
     */
    public static int lineStartOffset(String source, int line)
    {
        if (line <= 1)
            return 0;
        int current = 1;
        for (int i = 0; i < source.length(); i++)
        {
            if (source.charAt(i) == '\n')
            {
                current++;
                if (current == line)
                    return i + 1;
            }
        }
        return source.length();
    }

    /**
     * Get the end offset (exclusive) of the given line (1-based), not including the newline.
     */
    public static int lineEndOffset(String source, int line)
    {
        int start = lineStartOffset(source, line);
        int idx = source.indexOf('\n', start);
        return idx < 0 ? source.length() : idx;
    }

    /**
     * Extract the indentation (leading whitespace) of the line containing the given offset.
     */
    public static String indentAt(String source, int offset)
    {
        int lineStart = offset;
        while (lineStart > 0 && source.charAt(lineStart - 1) != '\n')
        {
            lineStart--;
        }
        int indentEnd = lineStart;
        while (indentEnd < source.length() && (source.charAt(indentEnd) == ' ' || source.charAt(indentEnd) == '\t'))
        {
            indentEnd++;
        }
        return source.substring(lineStart, indentEnd);
    }

    /**
     * Check if a line (identified by offset into source) contains only whitespace.
     */
    public static boolean isBlankLine(String source, int lineStartOffset)
    {
        for (int i = lineStartOffset; i < source.length(); i++)
        {
            char c = source.charAt(i);
            if (c == '\n')
                return true;
            if (c != ' ' && c != '\t' && c != '\r')
                return false;
        }
        return true;
    }

    /**
     * Check if the portion of the line before the offset is all whitespace.
     */
    public static boolean isOnlyWhitespaceBefore(String source, int offset)
    {
        for (int i = offset - 1; i >= 0; i--)
        {
            char c = source.charAt(i);
            if (c == '\n')
                return true;
            if (c != ' ' && c != '\t')
                return false;
        }
        return true; // start of file
    }

    /**
     * Check if the portion of the line after the offset is all whitespace (or newline/EOF).
     */
    public static boolean isOnlyWhitespaceAfter(String source, int offset)
    {
        for (int i = offset; i < source.length(); i++)
        {
            char c = source.charAt(i);
            if (c == '\n')
                return true;
            if (c != ' ' && c != '\t' && c != '\r')
                return false;
        }
        return true; // end of file
    }
}
