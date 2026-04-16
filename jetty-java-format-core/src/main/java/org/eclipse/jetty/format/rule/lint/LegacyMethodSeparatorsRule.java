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
 * Rejects legacy method separator comments such as {@code /* ===== * /} or {@code /* ----- * /}.
 * These decorative comments add noise without value.
 */
public class LegacyMethodSeparatorsRule implements LintRule
{
    private static final Pattern SEPARATOR_COMMENT = Pattern.compile(
        "/\\*\\s*[=*\\-]+\\s*\\*/");

    @Override
    public String name()
    {
        return "LegacyMethodSeparators";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        List<LintError> errors = new ArrayList<>();
        Matcher matcher = SEPARATOR_COMMENT.matcher(source);

        while (matcher.find())
        {
            int line = LineUtil.lineAt(source, matcher.start());
            if (!suppressions.isSuppressed(line, name()))
            {
                errors.add(new LintError(filename, line, name(),
                    "Legacy method separator comment is not allowed: '%s'"
                        .formatted(matcher.group().trim())));
            }
        }
        return errors;
    }
}
