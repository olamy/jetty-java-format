package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.LambdaExpr;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures lambda parameter names match the required pattern.
 * Equivalent to Checkstyle's LambdaParameterName.
 */
public class LambdaParameterNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z][a-zA-Z0-9]*$");

    @Override
    public String name()
    {
        return "LambdaParameterName";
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
            cu.findAll(LambdaExpr.class).forEach(lambda ->
            {
                for (Parameter param : lambda.getParameters())
                {
                    String paramName = param.getNameAsString();
                    int line = param.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                        !NAME_PATTERN.matcher(paramName).matches())
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Lambda parameter name '%s' does not match pattern '%s'"
                                .formatted(paramName, NAME_PATTERN.pattern())));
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
