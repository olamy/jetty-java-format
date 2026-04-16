package org.eclipse.jetty.format.maven;

import java.nio.file.Path;
import java.util.List;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.eclipse.jetty.format.JettyJavaFormat;

/**
 * Checks that Java source files conform to Jetty formatting rules.
 * Fails the build if violations are found.
 * <p>
 * Run {@code mvn jetty-java-format:apply} to auto-fix formatting issues.
 */
@Mojo(name = "check", defaultPhase = LifecyclePhase.VALIDATE, threadSafe = true)
public class CheckMojo extends AbstractFormatMojo
{
    @Parameter(property = "jetty.format.failOnViolation", defaultValue = "true")
    private boolean failOnViolation;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException
    {
        if (skip)
        {
            getLog().info("Jetty format check skipped.");
            return;
        }

        JettyJavaFormat formatter = new JettyJavaFormat();
        List<Path> files = collectJavaFiles();
        int violations = 0;

        for (Path file : files)
        {
            String source = readFile(file);
            String formatted = formatter.format(source);
            if (!formatted.equals(source))
            {
                violations++;
                getLog().error("Needs formatting: " + file);
            }
        }

        if (violations > 0)
        {
            String msg = "Found %d file(s) with formatting violations. Run 'mvn jetty-java-format:apply' to fix."
                .formatted(violations);
            getLog().error(msg);

            if (failOnViolation)
                throw new MojoFailureException(msg);
        }
        else
        {
            getLog().info("All files properly formatted (" + files.size() + " files checked).");
        }
    }
}
