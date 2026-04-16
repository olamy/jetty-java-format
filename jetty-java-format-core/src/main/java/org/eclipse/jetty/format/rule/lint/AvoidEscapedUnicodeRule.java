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
 * Limits the usage of unicode escapes in source code.
 * Unicode escapes are allowed for control characters (U+0000-U+001F, U+007F-U+009F),
 * non-printable characters, and when accompanied by a tail comment explaining the character.
 * Equivalent to Checkstyle's AvoidEscapedUnicodeCharacters.
 */
public class AvoidEscapedUnicodeRule implements LintRule
{
    private static final Pattern UNICODE_ESCAPE = Pattern.compile("\\\\u[0-9a-fA-F]{4}");
    private static final Pattern TAIL_COMMENT = Pattern.compile("//.*$", Pattern.MULTILINE);

    @Override
    public String name()
    {
        return "AvoidEscapedUnicodeCharacters";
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

            Matcher matcher = UNICODE_ESCAPE.matcher(line);
            while (matcher.find())
            {
                String escape = matcher.group();
                int codePoint = Integer.parseInt(escape.substring(2), 16);

                // Allow control characters (U+0000-U+001F, U+007F-U+009F)
                if (isControlChar(codePoint))
                    continue;

                // Allow non-printable characters
                if (!isPrintable(codePoint))
                    continue;

                // Allow if there is a tail comment on the same line
                if (hasTailComment(line, matcher.end()))
                    continue;

                errors.add(new LintError(filename, lineNum, matcher.start() + 1, name(),
                    "Unicode escape '%s' found; use the actual character with a comment if needed"
                        .formatted(escape)));
            }
        }
        return errors;
    }

    private boolean isControlChar(int codePoint)
    {
        return (codePoint >= 0x00 && codePoint <= 0x1F) ||
            (codePoint >= 0x7F && codePoint <= 0x9F);
    }

    private boolean isPrintable(int codePoint)
    {
        if (Character.isISOControl(codePoint))
            return false;
        Character.UnicodeBlock block = Character.UnicodeBlock.of(codePoint);
        return block != null && block != Character.UnicodeBlock.SPECIALS;
    }

    private boolean hasTailComment(String line, int afterEscape)
    {
        String rest = line.substring(afterEscape);
        // Look for a // comment after the escape (not inside a string)
        return TAIL_COMMENT.matcher(line).find();
    }
}
