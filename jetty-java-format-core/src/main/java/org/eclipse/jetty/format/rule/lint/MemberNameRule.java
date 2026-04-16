package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures non-static member (field) names match the required pattern.
 * Equivalent to Checkstyle's MemberName.
 */
public class MemberNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[_a-z][a-zA-Z0-9]*$");

    @Override
    public String name()
    {
        return "MemberName";
    }

    @Override
    public List<LintError> lint(String source, String filename, SuppressionTracker suppressions)
    {
        return doLint(source, filename, suppressions);
    }

    private List<LintError> doLint(String source, String filename, SuppressionTracker suppressions)
    {
        try
        {
            CompilationUnit cu = StaticJavaParser.parse(source);
            List<LintError> errors = new ArrayList<>();
            cu.findAll(FieldDeclaration.class).forEach(field ->
            {
                // Skip static fields — those follow a different naming convention
                if (field.hasModifier(Modifier.Keyword.STATIC))
                    return;

                for (VariableDeclarator var : field.getVariables())
                {
                    String fieldName = var.getNameAsString();
                    int line = var.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                        !NAME_PATTERN.matcher(fieldName).matches())
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Member name '%s' does not match pattern '%s'"
                                .formatted(fieldName, NAME_PATTERN.pattern())));
                    }
                }
            });
            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }
}
