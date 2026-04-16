package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures each variable declaration declares only one variable.
 * Equivalent to Checkstyle's MultipleVariableDeclarations.
 */
public class MultipleVariableDeclarationsRule implements LintRule
{
    @Override
    public String name()
    {
        return "MultipleVariableDeclarations";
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

            // Check field declarations
            cu.findAll(FieldDeclaration.class).forEach(field ->
            {
                if (field.getVariables().size() > 1)
                {
                    int line = field.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()))
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Only one variable definition per declaration allowed"));
                    }
                }
            });

            // Check local variable declarations
            cu.findAll(VariableDeclarationExpr.class).forEach(varDecl ->
            {
                if (varDecl.getVariables().size() > 1)
                {
                    int line = varDecl.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()))
                    {
                        errors.add(new LintError(filename, line, name(),
                            "Only one variable definition per declaration allowed"));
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
