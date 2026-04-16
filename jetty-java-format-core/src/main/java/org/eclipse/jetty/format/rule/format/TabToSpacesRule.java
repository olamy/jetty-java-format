package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Replaces tab characters with spaces.
 * Equivalent to Checkstyle's FileTabCharacter rule.
 */
public class TabToSpacesRule implements FormatRule
{
    private static final int TAB_SIZE = 4;

    @Override
    public String name()
    {
        return "FileTabCharacter";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        if (source.indexOf('\t') < 0)
            return source;

        StringBuilder sb = new StringBuilder(source.length());
        int col = 0;
        for (int i = 0; i < source.length(); i++)
        {
            char c = source.charAt(i);
            if (c == '\t')
            {
                int spaces = TAB_SIZE - (col % TAB_SIZE);
                sb.append(" ".repeat(spaces));
                col += spaces;
            }
            else
            {
                sb.append(c);
                if (c == '\n')
                    col = 0;
                else
                    col++;
            }
        }
        return sb.toString();
    }
}
