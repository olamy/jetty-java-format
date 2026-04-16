package org.eclipse.jetty.format;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jetty.format.rule.LintRule;
import org.eclipse.jetty.format.rule.RuleRegistry;

/**
 * Main entry point for Jetty Java code linting.
 * <p>
 * Applies all lint rules and returns a list of violations found.
 * Lint rules are read-only — they report issues but do not modify source code.
 * <p>
 * Usage:
 * <pre>
 * JettyJavaLint linter = new JettyJavaLint();
 * List&lt;LintError&gt; errors = linter.lint(source, "MyClass.java");
 * </pre>
 */
public class JettyJavaLint
{
    private final RuleRegistry registry;

    public JettyJavaLint()
    {
        this.registry = new RuleRegistry();
    }

    /**
     * Lint the given Java source code for violations of Jetty conventions.
     *
     * @param source the Java source code
     * @param filename the source file name (used for OuterTypeFilename checks)
     * @return list of violations found, empty if none
     */
    public List<LintError> lint(String source, String filename)
    {
        if (source == null || source.isEmpty())
            return List.of();

        SuppressionTracker suppressions = SuppressionTracker.parse(source);
        List<LintError> allErrors = new ArrayList<>();

        for (LintRule rule : registry.getLintRules())
        {
            allErrors.addAll(rule.lint(source, filename, suppressions));
        }

        return allErrors;
    }
}
