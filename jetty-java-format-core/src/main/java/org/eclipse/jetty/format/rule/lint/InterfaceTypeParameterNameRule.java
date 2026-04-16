package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.type.TypeParameter;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures interface type parameter names match the required pattern.
 * Equivalent to Checkstyle's InterfaceTypeParameterName.
 */
public class InterfaceTypeParameterNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Z][A-Z0-9]*$");

    @Override
    public String name()
    {
        return "InterfaceTypeParameterName";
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
            cu.findAll(ClassOrInterfaceDeclaration.class).stream()
                .filter(ClassOrInterfaceDeclaration::isInterface)
                .forEach(ifaceDecl ->
                {
                    for (TypeParameter tp : ifaceDecl.getTypeParameters())
                    {
                        String tpName = tp.getNameAsString();
                        int line = tp.getBegin().map(pos -> pos.line).orElse(0);
                        if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                            !NAME_PATTERN.matcher(tpName).matches())
                        {
                            errors.add(new LintError(filename, line, name(),
                                "Interface type parameter name '%s' does not match pattern '%s'"
                                    .formatted(tpName, NAME_PATTERN.pattern())));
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
