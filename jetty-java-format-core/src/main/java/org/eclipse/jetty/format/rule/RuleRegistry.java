package org.eclipse.jetty.format.rule;

import java.util.List;

import org.eclipse.jetty.format.rule.format.AllmanBraceRule;
import org.eclipse.jetty.format.rule.format.AnnotationLocationRule;
import org.eclipse.jetty.format.rule.format.ArrayTypeStyleRule;
import org.eclipse.jetty.format.rule.format.EmptyLineSeparatorRule;
import org.eclipse.jetty.format.rule.format.GenericWhitespaceRule;
import org.eclipse.jetty.format.rule.format.MethodParamPadRule;
import org.eclipse.jetty.format.rule.format.NoWhitespaceAfterRule;
import org.eclipse.jetty.format.rule.format.NoWhitespaceBeforeRule;
import org.eclipse.jetty.format.rule.format.OperatorWrapRule;
import org.eclipse.jetty.format.rule.format.ParenPadRule;
import org.eclipse.jetty.format.rule.format.SeparatorWrapRule;
import org.eclipse.jetty.format.rule.format.TabToSpacesRule;
import org.eclipse.jetty.format.rule.format.WhitespaceAfterRule;
import org.eclipse.jetty.format.rule.format.WhitespaceAroundRule;
import org.eclipse.jetty.format.rule.lint.AvoidEscapedUnicodeRule;
import org.eclipse.jetty.format.rule.lint.AvoidStarImportRule;
import org.eclipse.jetty.format.rule.lint.CatchParameterNameRule;
import org.eclipse.jetty.format.rule.lint.ClassTypeParameterNameRule;
import org.eclipse.jetty.format.rule.lint.EmptyBlockRule;
import org.eclipse.jetty.format.rule.lint.EmptyCatchBlockRule;
import org.eclipse.jetty.format.rule.lint.FallThroughRule;
import org.eclipse.jetty.format.rule.lint.IllegalTokenTextRule;
import org.eclipse.jetty.format.rule.lint.InterfaceTypeParameterNameRule;
import org.eclipse.jetty.format.rule.lint.LambdaParameterNameRule;
import org.eclipse.jetty.format.rule.lint.LegacyMethodSeparatorsRule;
import org.eclipse.jetty.format.rule.lint.LocalVariableNameRule;
import org.eclipse.jetty.format.rule.lint.MemberNameRule;
import org.eclipse.jetty.format.rule.lint.MethodNameRule;
import org.eclipse.jetty.format.rule.lint.MethodTypeParameterNameRule;
import org.eclipse.jetty.format.rule.lint.ModifierOrderRule;
import org.eclipse.jetty.format.rule.lint.MultipleVariableDeclarationsRule;
import org.eclipse.jetty.format.rule.lint.NoFinalizerRule;
import org.eclipse.jetty.format.rule.lint.NoLineWrapRule;
import org.eclipse.jetty.format.rule.lint.OneStatementPerLineRule;
import org.eclipse.jetty.format.rule.lint.OneTopLevelClassRule;
import org.eclipse.jetty.format.rule.lint.OuterTypeFilenameRule;
import org.eclipse.jetty.format.rule.lint.PackageNameRule;
import org.eclipse.jetty.format.rule.lint.ParameterNameRule;
import org.eclipse.jetty.format.rule.lint.TypeNameRule;
import org.eclipse.jetty.format.rule.lint.UpperEllRule;

/**
 * Registry of all formatting and lint rules in the correct execution order.
 */
public class RuleRegistry
{
    private static final List<FormatRule> FORMAT_RULES = List.of(
        // Order matters: tabs first, then structural changes, then whitespace
        new TabToSpacesRule(),
        new AnnotationLocationRule(),
        new AllmanBraceRule(),
        new EmptyLineSeparatorRule(),
        new WhitespaceAfterRule(),
        new NoWhitespaceAfterRule(),
        new NoWhitespaceBeforeRule(),
        new WhitespaceAroundRule(),
        new GenericWhitespaceRule(),
        new MethodParamPadRule(),
        new ParenPadRule(),
        new OperatorWrapRule(),
        new SeparatorWrapRule(),
        new ArrayTypeStyleRule()
    );

    private static final List<LintRule> LINT_RULES = List.of(
        // Naming rules
        new CatchParameterNameRule(),
        new ClassTypeParameterNameRule(),
        new InterfaceTypeParameterNameRule(),
        new MethodTypeParameterNameRule(),
        new MemberNameRule(),
        new MethodNameRule(),
        new LambdaParameterNameRule(),
        new LocalVariableNameRule(),
        new ParameterNameRule(),
        new PackageNameRule(),
        new TypeNameRule(),
        // Code quality rules
        new EmptyBlockRule(),
        new EmptyCatchBlockRule(),
        new FallThroughRule(),
        new IllegalTokenTextRule(),
        new AvoidEscapedUnicodeRule(),
        new AvoidStarImportRule(),
        new NoLineWrapRule(),
        new OneTopLevelClassRule(),
        new OuterTypeFilenameRule(),
        new ModifierOrderRule(),
        new MultipleVariableDeclarationsRule(),
        new NoFinalizerRule(),
        new OneStatementPerLineRule(),
        new UpperEllRule(),
        new LegacyMethodSeparatorsRule()
    );

    public List<FormatRule> getFormatRules()
    {
        return FORMAT_RULES;
    }

    public List<LintRule> getLintRules()
    {
        return LINT_RULES;
    }
}
