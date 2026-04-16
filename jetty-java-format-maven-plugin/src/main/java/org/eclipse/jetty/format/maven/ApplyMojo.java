package org.eclipse.jetty.format.maven;

import java.nio.file.Path;
import java.util.List;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.eclipse.jetty.format.JettyJavaFormat;

/**
 * Auto-fixes Java source files to conform to Jetty formatting rules.
 * <p>
 * Usage: {@code mvn jetty-java-format:apply}
 */
@Mojo(name = "apply", threadSafe = true)
public class ApplyMojo extends AbstractFormatMojo
{
    @Override
    public void execute() throws MojoExecutionException, MojoFailureException
    {
        if (skip)
        {
            getLog().info("Jetty format apply skipped.");
            return;
        }

        JettyJavaFormat formatter = new JettyJavaFormat();
        List<Path> files = collectJavaFiles();
        int changed = 0;

        for (Path file : files)
        {
            String source = readFile(file);
            String formatted = formatter.format(source);
            if (!formatted.equals(source))
            {
                writeFile(file, formatted);
                changed++;
                getLog().info("Formatted: " + file);
            }
        }

        getLog().info(changed + " file(s) formatted out of " + files.size() + " checked.");
    }
}
