package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.nodeTypes.NodeWithModifiers;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Enforces the standard Java modifier order as defined in JLS 8.1.1, 8.3.1, 8.4.3.
 * Order: public, protected, private, abstract, default, static, sealed, non-sealed,
 * final, transient, volatile, synchronized, native, strictfp.
 * Equivalent to Checkstyle's ModifierOrder.
 */
public class ModifierOrderRule implements LintRule
{
    /**
     * Standard modifier order per JLS.
     */
    private static final List<String> MODIFIER_ORDER = List.of(
        "public", "protected", "private",
        "abstract", "default", "static",
        "sealed", "non-sealed",
        "final", "transient", "volatile",
        "synchronized", "native", "strictfp"
    );

    @Override
    public String name()
    {
        return "ModifierOrder";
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
                checkModifiers(decl, filename, suppressions, errors));

            cu.findAll(EnumDeclaration.class).forEach(decl ->
                checkModifiers(decl, filename, suppressions, errors));

            cu.findAll(MethodDeclaration.class).forEach(decl ->
                checkModifiers(decl, filename, suppressions, errors));

            cu.findAll(FieldDeclaration.class).forEach(decl ->
                checkModifiers(decl, filename, suppressions, errors));

            cu.findAll(ConstructorDeclaration.class).forEach(decl ->
                checkModifiers(decl, filename, suppressions, errors));

            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }

    private void checkModifiers(NodeWithModifiers<?> node, String filename,
                                SuppressionTracker suppressions, List<LintError> errors)
    {
        NodeList<Modifier> modifiers = node.getModifiers();
        if (modifiers.size() < 2)
            return;

        int line = modifiers.get(0).getBegin().map(pos -> pos.line).orElse(0);
        if (line > 0 && suppressions.isSuppressed(line, name()))
            return;

        List<String> modStrings = modifiers.stream()
            .map(m -> m.getKeyword().asString())
            .toList();

        // Check that the modifiers are in the correct relative order
        int lastIndex = -1;
        for (String mod : modStrings)
        {
            int idx = MODIFIER_ORDER.indexOf(mod);
            if (idx < 0)
                continue; // Annotation or unknown modifier, skip
            if (idx < lastIndex)
            {
                errors.add(new LintError(filename, line, name(),
                    "Modifier '%s' is out of order; expected order: %s"
                        .formatted(mod, String.join(" ", modStrings))));
                return; // Report once per declaration
            }
            lastIndex = idx;
        }
    }
}
