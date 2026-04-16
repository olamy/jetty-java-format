package org.eclipse.jetty.format.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.jetty.format.JettyJavaFormat;
import org.eclipse.jetty.format.JettyJavaLint;
import org.eclipse.jetty.format.LintError;

/**
 * Command-line interface for Jetty Java Format.
 * <p>
 * Usage:
 * <pre>
 * java -jar jetty-java-format-cli.jar [options] &lt;files...&gt;
 *
 * Options:
 *   --format    Auto-fix formatting issues (default)
 *   --lint      Report lint violations
 *   --check     Exit non-zero if formatting changes needed
 *   --diff      Show unified diff of changes
 *   -q          Quiet mode
 * </pre>
 */
public class Main
{
    private enum Mode
    {
        FORMAT,
        LINT,
        CHECK,
        DIFF
    }

    public static void main(String[] args)
    {
        Mode mode = Mode.FORMAT;
        boolean quiet = false;
        List<String> files = new ArrayList<>();

        for (String arg : args)
        {
            switch (arg)
            {
                case "--format" -> mode = Mode.FORMAT;
                case "--lint" -> mode = Mode.LINT;
                case "--check" -> mode = Mode.CHECK;
                case "--diff" -> mode = Mode.DIFF;
                case "-q", "--quiet" -> quiet = true;
                case "-h", "--help" ->
                {
                    printUsage();
                    System.exit(0);
                }
                default -> files.add(arg);
            }
        }

        // stdin/stdout mode for Spotless nativeCmd integration
        if (files.isEmpty() && mode == Mode.FORMAT)
        {
            runStdinFormat();
            return;
        }

        if (files.isEmpty())
        {
            System.err.println("Error: no files specified.");
            printUsage();
            System.exit(2);
        }

        int exitCode = 0;

        try
        {
            switch (mode)
            {
                case FORMAT -> exitCode = runFormat(files, quiet);
                case LINT -> exitCode = runLint(files, quiet);
                case CHECK -> exitCode = runCheck(files, quiet);
                case DIFF -> exitCode = runDiff(files);
            }
        }
        catch (IOException ex)
        {
            System.err.println("Error: " + ex.getMessage());
            System.exit(2);
        }

        System.exit(exitCode);
    }

    private static void runStdinFormat()
    {
        try
        {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            char[] buf = new char[8192];
            int read;
            while ((read = reader.read(buf)) != -1)
            {
                sb.append(buf, 0, read);
            }
            JettyJavaFormat formatter = new JettyJavaFormat();
            String formatted = formatter.format(sb.toString());
            System.out.print(formatted);
        }
        catch (IOException ex)
        {
            System.err.println("Error reading stdin: " + ex.getMessage());
            System.exit(2);
        }
    }

    private static int runFormat(List<String> files, boolean quiet) throws IOException
    {
        JettyJavaFormat formatter = new JettyJavaFormat();
        int changed = 0;

        for (Path path : collectJavaFiles(files))
        {
            String source = Files.readString(path, StandardCharsets.UTF_8);
            String formatted = formatter.format(source);

            if (!formatted.equals(source))
            {
                Files.writeString(path, formatted, StandardCharsets.UTF_8);
                changed++;
                if (!quiet)
                    System.out.println("Formatted: " + path);
            }
        }

        if (!quiet)
            System.out.println(changed + " file(s) formatted.");

        return 0;
    }

    private static int runLint(List<String> files, boolean quiet) throws IOException
    {
        JettyJavaLint linter = new JettyJavaLint();
        int totalErrors = 0;

        for (Path path : collectJavaFiles(files))
        {
            String source = Files.readString(path, StandardCharsets.UTF_8);
            String filename = path.getFileName().toString();
            List<LintError> errors = linter.lint(source, filename);

            if (!errors.isEmpty())
            {
                totalErrors += errors.size();
                for (LintError error : errors)
                {
                    System.err.println(error);
                }
            }
        }

        if (!quiet && totalErrors == 0)
            System.out.println("No lint violations found.");

        return totalErrors > 0 ? 1 : 0;
    }

    private static int runCheck(List<String> files, boolean quiet) throws IOException
    {
        JettyJavaFormat formatter = new JettyJavaFormat();
        int violations = 0;

        for (Path path : collectJavaFiles(files))
        {
            String source = Files.readString(path, StandardCharsets.UTF_8);
            String formatted = formatter.format(source);

            if (!formatted.equals(source))
            {
                violations++;
                if (!quiet)
                    System.err.println("Needs formatting: " + path);
            }
        }

        if (!quiet)
        {
            if (violations > 0)
                System.err.println(violations + " file(s) need formatting.");
            else
                System.out.println("All files properly formatted.");
        }

        return violations > 0 ? 1 : 0;
    }

    private static int runDiff(List<String> files) throws IOException
    {
        JettyJavaFormat formatter = new JettyJavaFormat();
        int violations = 0;

        for (Path path : collectJavaFiles(files))
        {
            String source = Files.readString(path, StandardCharsets.UTF_8);
            String formatted = formatter.format(source);

            if (!formatted.equals(source))
            {
                violations++;
                System.out.println("--- " + path);
                System.out.println("+++ " + path + " (formatted)");
                printSimpleDiff(source, formatted);
            }
        }

        return violations > 0 ? 1 : 0;
    }

    private static List<Path> collectJavaFiles(List<String> paths) throws IOException
    {
        List<Path> result = new ArrayList<>();
        for (String pathStr : paths)
        {
            Path path = Path.of(pathStr);
            if (Files.isDirectory(path))
            {
                Files.walkFileTree(path, new SimpleFileVisitor<>()
                {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    {
                        if (file.toString().endsWith(".java"))
                            result.add(file);
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
            else if (pathStr.endsWith(".java"))
            {
                result.add(path);
            }
        }
        return result;
    }

    private static void printSimpleDiff(String original, String formatted)
    {
        String[] origLines = original.split("\n", -1);
        String[] fmtLines = formatted.split("\n", -1);
        int maxLen = Math.max(origLines.length, fmtLines.length);

        for (int i = 0; i < maxLen; i++)
        {
            String orig = i < origLines.length ? origLines[i] : "";
            String fmt = i < fmtLines.length ? fmtLines[i] : "";
            if (!orig.equals(fmt))
            {
                System.out.println("@@ line " + (i + 1) + " @@");
                if (i < origLines.length)
                    System.out.println("- " + orig);
                if (i < fmtLines.length)
                    System.out.println("+ " + fmt);
            }
        }
    }

    private static void printUsage()
    {
        System.out.println("""
            Usage: jetty-java-format [options] <files...>

            Options:
              --format    Auto-fix formatting issues (default)
              --lint      Report lint violations
              --check     Exit non-zero if formatting changes needed
              --diff      Show unified diff of changes
              -q          Quiet mode
              -h          Show this help

            Files can be individual .java files or directories (recursive).
            """);
    }
}
