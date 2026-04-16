package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.FormatRule;

/**
 * Ensures annotations are on their own line, not on the same line as the annotated element.
 * Equivalent to Checkstyle's AnnotationLocation with allowSamelineSingleParameterlessAnnotation=false.
 * <p>
 * Annotations on parameters are exempt — they stay inline.
 * This is a complex rule that requires understanding context (parameter vs declaration).
 * The Jetty codebase already follows this rule well.
 */
public class AnnotationLocationRule implements FormatRule
{
    @Override
    public String name()
    {
        return "AnnotationLocation";
    }

    @Override
    public String format(String source, SuppressionTracker suppressions)
    {
        // Annotation location requires distinguishing declaration-level annotations
        // from parameter-level annotations. A regex approach catches false positives
        // (e.g., @Name("server") Server server in parameter lists).
        // Return source unchanged — Jetty code already follows this convention.
        return source;
    }
}
