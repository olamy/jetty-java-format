package org.eclipse.jetty.format.spotless;

import org.eclipse.jetty.format.JettyJavaFormat;

/**
 * Spotless FormatterStep adapter for Jetty Java Format.
 * <p>
 * This class is loaded by Spotless via the {@code <custom>} step configuration.
 * It exposes a static {@code format(String)} method that Spotless calls for each file.
 * <p>
 * Configuration in the POM:
 * <pre>{@code
 * <custom>
 *   <name>jetty-java-format</name>
 *   <className>org.eclipse.jetty.format.spotless.JettyFormatStep</className>
 *   <dependencies>
 *     <dependency>
 *       <groupId>org.eclipse.jetty.tools</groupId>
 *       <artifactId>jetty-java-format-spotless</artifactId>
 *       <version>${jetty-java-format.version}</version>
 *     </dependency>
 *   </dependencies>
 * </custom>
 * }</pre>
 */
public class JettyFormatStep
{
    private static final JettyJavaFormat FORMATTER = new JettyJavaFormat();

    private JettyFormatStep()
    {
    }

    /**
     * Format the given Java source code according to Jetty conventions.
     * Called by Spotless for each Java file.
     *
     * @param source the Java source code
     * @return the formatted source code
     */
    public static String format(String source)
    {
        return FORMATTER.format(source);
    }
}
