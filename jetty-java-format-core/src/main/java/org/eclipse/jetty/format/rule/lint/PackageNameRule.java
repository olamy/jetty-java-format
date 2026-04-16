package org.eclipse.jetty.format.rule.lint;

import java.util.List;
import java.util.regex.Pattern;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures the package name matches the required pattern.
 * Equivalent to Checkstyle's PackageName.
 */
public class PackageNameRule implements LintRule
{
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-z]+(\\.[a-zA-Z_][a-zA-Z0-9_]*)*$");

    @Override
    public String name()
    {
        return "PackageName";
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
            if (cu.getPackageDeclaration().isEmpty())
                return List.of();

            PackageDeclaration pkg = cu.getPackageDeclaration().get();
            String pkgName = pkg.getNameAsString();
            int line = pkg.getBegin().map(pos -> pos.line).orElse(0);
            if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                !NAME_PATTERN.matcher(pkgName).matches())
            {
                return List.of(new LintError(filename, line, name(),
                    "Package name '%s' does not match pattern '%s'"
                        .formatted(pkgName, NAME_PATTERN.pattern())));
            }
            return List.of();
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }
}
