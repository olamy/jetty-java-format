package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures type names (classes, interfaces, enums, records) match the required pattern.
 * Equivalent to Checkstyle's TypeName.
 */
public class TypeNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Z][a-zA-Z0-9]*$");

    @Override
    public String name()
    {
        return "TypeName";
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

            cu.findAll(ClassOrInterfaceDeclaration.class).forEach(decl ->
                checkTypeName(decl.getNameAsString(),
                    decl.getBegin().map(pos -> pos.line).orElse(0),
                    filename, suppressions, errors));

            cu.findAll(EnumDeclaration.class).forEach(decl ->
                checkTypeName(decl.getNameAsString(),
                    decl.getBegin().map(pos -> pos.line).orElse(0),
                    filename, suppressions, errors));

            cu.findAll(RecordDeclaration.class).forEach(decl ->
                checkTypeName(decl.getNameAsString(),
                    decl.getBegin().map(pos -> pos.line).orElse(0),
                    filename, suppressions, errors));

            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }

    private void checkTypeName(String typeName, int line, String filename,
                               SuppressionTracker suppressions, List<LintError> errors)
    {
        if (line > 0 && !suppressions.isSuppressed(line, name()) &&
            !NAME_PATTERN.matcher(typeName).matches())
        {
            errors.add(new LintError(filename, line, name(),
                "Type name '%s' does not match pattern '%s'"
                    .formatted(typeName, NAME_PATTERN.pattern())));
        }
    }
}
