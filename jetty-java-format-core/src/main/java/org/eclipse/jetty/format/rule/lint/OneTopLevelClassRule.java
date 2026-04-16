package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures only one top-level class per file.
 * Equivalent to Checkstyle's OneTopLevelClass.
 */
public class OneTopLevelClassRule implements LintRule
{
    @Override
    public String name()
    {
        return "OneTopLevelClass";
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
            List<TypeDeclaration<?>> topLevelTypes = cu.getTypes();

            if (topLevelTypes.size() <= 1)
                return List.of();

            List<LintError> errors = new ArrayList<>();
            // Report all types after the first one
            for (int i = 1; i < topLevelTypes.size(); i++)
            {
                TypeDeclaration<?> type = topLevelTypes.get(i);
                int line = type.getBegin().map(pos -> pos.line).orElse(0);
                if (line > 0 && !suppressions.isSuppressed(line, name()))
                {
                    errors.add(new LintError(filename, line, name(),
                        "Only one top-level class per file; found '%s'"
                            .formatted(type.getNameAsString())));
                }
            }
            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }
}
