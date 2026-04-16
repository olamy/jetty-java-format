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
 * Prohibits star (wildcard) imports.
 * Equivalent to Checkstyle's AvoidStarImport.
 */
public class AvoidStarImportRule implements LintRule
{
    private static final Pattern STAR_IMPORT = Pattern.compile(
        "^\\s*import\\s+(static\\s+)?[\\w.]+\\.\\*\\s*;", Pattern.MULTILINE);

    @Override
    public String name()
    {
        return "AvoidStarImport";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        List<LintError> errors = new ArrayList<>();
        Matcher matcher = STAR_IMPORT.matcher(source);

        while (matcher.find())
        {
            int line = LineUtil.lineAt(source, matcher.start());
            if (!suppressions.isSuppressed(line, name()))
            {
                errors.add(new LintError(filename, line, name(),
                    "Star import is not allowed: '%s'"
                        .formatted(matcher.group().trim())));
            }
        }
        return errors;
    }
}
