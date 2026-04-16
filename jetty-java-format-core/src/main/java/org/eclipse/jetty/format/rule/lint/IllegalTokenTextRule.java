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
 * Rejects specific unicode and octal escape sequences in string and character literals.
 * These escapes have cleaner alternatives (e.g., use '\t' instead of '\u0009').
 * Equivalent to Checkstyle's IllegalTokenText for STRING_LITERAL and CHAR_LITERAL.
 */
public class IllegalTokenTextRule implements LintRule
{
    private static final Pattern ILLEGAL_ESCAPE = Pattern.compile(
        "\\\\u00(09|0[aA]|0[cC]|0[dD]|22|27|5[Cc])" +
            "|\\\\(0(10|11|12|14|15|42|47)|134)");

    // Match string literals and char literals in source (possessive quantifiers to prevent backtracking)
    private static final Pattern STRING_LITERAL = Pattern.compile(
        "\"(?:[^\"\\\\]++|\\\\.)*+\"|'(?:[^'\\\\]++|\\\\.)*+'");

    @Override
    public String name()
    {
        return "IllegalTokenText";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        List<LintError> errors = new ArrayList<>();
        Matcher literalMatcher = STRING_LITERAL.matcher(source);

        while (literalMatcher.find())
        {
            String literal = literalMatcher.group();
            Matcher escapeMatcher = ILLEGAL_ESCAPE.matcher(literal);
            if (escapeMatcher.find())
            {
                int line = LineUtil.lineAt(source, literalMatcher.start());
                if (!suppressions.isSuppressed(line, name()))
                {
                    errors.add(new LintError(filename, line, name(),
                        "Use the special escape sequence instead of octal/unicode escape '%s'"
                            .formatted(escapeMatcher.group())));
                }
            }
        }
        return errors;
    }
}
