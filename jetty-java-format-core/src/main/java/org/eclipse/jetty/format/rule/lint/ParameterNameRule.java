package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures method and constructor parameter names match the required pattern.
 * Equivalent to Checkstyle's ParameterName.
 */
public class ParameterNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z][a-zA-Z0-9]*$");

    @Override
    public String name()
    {
        return "ParameterName";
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

            // Check method parameters
            cu.findAll(MethodDeclaration.class).forEach(method ->
            {
                for (Parameter param : method.getParameters())
                {
                    checkParameter(param, filename, suppressions, errors);
                }
            });

            // Check constructor parameters
            cu.findAll(ConstructorDeclaration.class).forEach(ctor ->
            {
                for (Parameter param : ctor.getParameters())
                {
                    checkParameter(param, filename, suppressions, errors);
                }
            });

            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }

    private void checkParameter(Parameter param, String filename,
                                SuppressionTracker suppressions, List<LintError> errors)
    {
        String paramName = param.getNameAsString();
        int line = param.getBegin().map(pos -> pos.line).orElse(0);
        if (line > 0 && !suppressions.isSuppressed(line, name()) &&
            !NAME_PATTERN.matcher(paramName).matches())
        {
            errors.add(new LintError(filename, line, name(),
                "Parameter name '%s' does not match pattern '%s'"
                    .formatted(paramName, NAME_PATTERN.pattern())));
        }
    }
}
