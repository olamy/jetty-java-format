package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures local variable names match the required pattern.
 * Equivalent to Checkstyle's LocalVariableName.
 */
public class LocalVariableNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z][a-zA-Z0-9]*$");

    @Override
    public String name()
    {
        return "LocalVariableName";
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
            cu.findAll(VariableDeclarationExpr.class).forEach(varDeclExpr ->
            {
                for (VariableDeclarator var : varDeclExpr.getVariables())
                {
                    String varName = var.getNameAsString();
                    int line = var.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                        !NAME_PATTERN.matcher(varName).matches())
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Local variable name '%s' does not match pattern '%s'"
                                .formatted(varName, NAME_PATTERN.pattern())));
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
