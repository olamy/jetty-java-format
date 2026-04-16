package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Prohibits finalize() methods.
 * Equivalent to Checkstyle's NoFinalizer.
 */
public class NoFinalizerRule implements LintRule
{
    @Override
    public String name()
    {
        return "NoFinalizer";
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
                if ("finalize".equals(method.getNameAsString()) &&
                    method.getParameters().isEmpty())
                {
                    int line = method.getName().getBegin()
                        .map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()))
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Avoid using finalize(); it is deprecated and unreliable"));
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
