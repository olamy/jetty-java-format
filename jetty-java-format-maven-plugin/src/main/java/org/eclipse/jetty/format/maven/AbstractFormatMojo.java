package org.eclipse.jetty.format.maven;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

/**
 * Base class for format/check/lint mojos with shared file collection logic.
 */
public abstract class AbstractFormatMojo extends AbstractMojo
{
    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    protected MavenProject project;

    @Parameter(property = "jetty.format.skip", defaultValue = "false")
    protected boolean skip;

    @Parameter(property = "jetty.format.includeTests", defaultValue = "true")
    protected boolean includeTests;

    /**
     * File patterns to exclude (glob patterns).
     */
    @Parameter
    protected List<String> excludes;

    protected List<Path> collectJavaFiles() throws MojoExecutionException
    {
        List<File> sourceRoots = new ArrayList<>();
        for (Object root : project.getCompileSourceRoots())
        {
            sourceRoots.add(new File((String)root));
        }
        if (includeTests)
        {
            for (Object root : project.getTestCompileSourceRoots())
            {
                sourceRoots.add(new File((String)root));
            }
        }

        List<Path> javaFiles = new ArrayList<>();
        for (File sourceRoot : sourceRoots)
        {
            if (!sourceRoot.isDirectory())
                continue;

            try
            {
                Files.walkFileTree(sourceRoot.toPath(), new SimpleFileVisitor<>()
                {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    {
                        if (!file.toString().endsWith(".java"))
                            return FileVisitResult.CONTINUE;

                        String relativePath = sourceRoot.toPath().relativize(file).toString();
                        if (isExcluded(relativePath))
                            return FileVisitResult.CONTINUE;

                        javaFiles.add(file);
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
            catch (IOException ex)
            {
                throw new MojoExecutionException("Failed to walk source directory: " + sourceRoot, ex);
            }
        }
        return javaFiles;
    }

    protected String readFile(Path file) throws MojoExecutionException
    {
        try
        {
            return Files.readString(file, StandardCharsets.UTF_8);
        }
        catch (IOException ex)
        {
            throw new MojoExecutionException("Failed to read " + file, ex);
        }
    }

    protected void writeFile(Path file, String content) throws MojoExecutionException
    {
        try
        {
            Files.writeString(file, content, StandardCharsets.UTF_8);
        }
        catch (IOException ex)
        {
            throw new MojoExecutionException("Failed to write " + file, ex);
        }
    }

    private boolean isExcluded(String path)
    {
        if (path.endsWith("module-info.java"))
            return true;

        if (path.contains("org/eclipse/jetty/quic/quiche/"))
            return true;

        if (excludes != null)
        {
            for (String pattern : excludes)
            {
                if (path.contains(pattern.replace("**/", "").replace("**", "")))
                    return true;
            }
        }

        return false;
    }
}
