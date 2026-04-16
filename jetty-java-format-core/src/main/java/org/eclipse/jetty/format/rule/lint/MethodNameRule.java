package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures method names match the required pattern.
 * Equivalent to Checkstyle's MethodName.
 */
public class MethodNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-z][a-zA-Z0-9]*[_0-9]*$");

    @Override
    public String name()
    {
        return "MethodName";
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
            cu.findAll(MethodDeclaration.class).forEach(method ->
            {
                String methodName = method.getNameAsString();
                int line = method.getName().getBegin()
                    .map(pos -> pos.line).orElse(0);
                if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                    !NAME_PATTERN.matcher(methodName).matches())
                {
                    errors.add(new LintError(filename, line, name(),
                        "Method name '%s' does not match pattern '%s'"
                            .formatted(methodName, NAME_PATTERN.pattern())));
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
