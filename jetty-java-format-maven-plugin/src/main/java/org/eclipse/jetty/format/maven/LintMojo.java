package org.eclipse.jetty.format.maven;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.eclipse.jetty.format.JettyJavaLint;
import org.eclipse.jetty.format.LintError;

/**
 * Reports lint violations (naming, code quality) without modifying files.
 */
@Mojo(name = "lint", defaultPhase = LifecyclePhase.VALIDATE, threadSafe = true)
public class LintMojo extends AbstractFormatMojo
{
    @Parameter(property = "jetty.format.failOnViolation", defaultValue = "true")
    private boolean failOnViolation;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException
    {
        if (skip)
        {
            getLog().info("Jetty lint check skipped.");
            return;
        }

        JettyJavaLint linter = new JettyJavaLint();
        List<Path> files = collectJavaFiles();
        List<LintError> allErrors = new ArrayList<>();

        for (Path file : files)
        {
            String source = readFile(file);
            String filename = file.getFileName().toString();
            List<LintError> errors = linter.lint(source, filename);
            allErrors.addAll(errors);
        }

        if (!allErrors.isEmpty())
        {
            getLog().error("Found " + allErrors.size() + " lint violation(s):");
            for (LintError error : allErrors)
            {
                getLog().error("  " + error);
            }

            if (failOnViolation)
                throw new MojoFailureException("Found " + allErrors.size() + " lint violation(s).");
        }
        else
        {
            getLog().info("No lint violations found (" + files.size() + " files checked).");
        }
    }
}
