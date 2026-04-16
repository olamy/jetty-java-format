package org.eclipse.jetty.format.rule.lint;

import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.TypeDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures the filename matches the name of the public top-level type.
 * Equivalent to Checkstyle's OuterTypeFilename.
 */
public class OuterTypeFilenameRule implements LintRule
{
    @Override
    public String name()
    {
        return "OuterTypeFilename";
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
            List<TypeDeclaration<?>> types = cu.getTypes();
            if (types.isEmpty())
                return List.of();

            // Extract the base filename without path and extension
            String baseName = filename;
            int lastSlash = baseName.lastIndexOf('/');
            if (lastSlash >= 0)
                baseName = baseName.substring(lastSlash + 1);
            int lastBackslash = baseName.lastIndexOf('\\');
            if (lastBackslash >= 0)
                baseName = baseName.substring(lastBackslash + 1);
            if (baseName.endsWith(".java"))
                baseName = baseName.substring(0, baseName.length() - 5);

            // Find the public type
            for (TypeDeclaration<?> type : types)
            {
                if (type.hasModifier(Modifier.Keyword.PUBLIC))
                {
                    String typeName = type.getNameAsString();
                    int line = type.getBegin().map(pos -> pos.line).orElse(1);
                    if (!suppressions.isSuppressed(line, name()) &&
                        !typeName.equals(baseName))
                    {
                        return List.of(new LintError(filename, line, name(),
                            "File name '%s.java' does not match public type '%s'"
                                .formatted(baseName, typeName)));
                    }
                    return List.of();
                }
            }

            // No public type — check if the first type matches the filename
            String firstName = types.get(0).getNameAsString();
            int line = types.get(0).getBegin().map(pos -> pos.line).orElse(1);
            if (!suppressions.isSuppressed(line, name()) &&
                !firstName.equals(baseName))
            {
                return List.of(new LintError(filename, line, name(),
                    "File name '%s.java' does not match outer type '%s'"
                        .formatted(baseName, firstName)));
            }
            return List.of();
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }
}
