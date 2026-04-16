package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.CatchClause;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Ensures empty catch blocks name the exception parameter "ignored".
 * Equivalent to Checkstyle's EmptyCatchBlock with exceptionVariableName="ignored".
 */
public class EmptyCatchBlockRule implements LintRule
{
    private static final String REQUIRED_NAME = "ignored";

    @Override
    public String name()
    {
        return "EmptyCatchBlock";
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
            String[] lines = source.split("\n", -1);

            cu.findAll(CatchClause.class).forEach(catchClause ->
            {
                if (catchClause.getBody().getStatements().isEmpty())
                {
                    // Body has no statements — check if there is a comment inside
                    int startLine = catchClause.getBody().getBegin()
                        .map(pos -> pos.line).orElse(0);
                    int endLine = catchClause.getBody().getEnd()
                        .map(pos -> pos.line).orElse(0);

                    boolean hasComment = hasCommentInBlock(lines, startLine, endLine);
                    if (!hasComment)
                    {
                        String paramName = catchClause.getParameter().getNameAsString();
                        int line = catchClause.getBegin()
                            .map(pos -> pos.line).orElse(0);
                        if (line > 0 && !suppressions.isSuppressed(line, name()) &&
                            !REQUIRED_NAME.equals(paramName))
                        {
                            errors.add(new LintError(filename, line, name(),
                                "Empty catch block exception variable must be named '%s', found '%s'"
                                    .formatted(REQUIRED_NAME, paramName)));
                        }
                    }
                }
            });
            return errors;
        }
        catch (Exception ignored)
        {
            return List.of();
        }
    }

    private boolean hasCommentInBlock(String[] lines, int startLine, int endLine)
    {
        for (int i = startLine; i < endLine && i <= lines.length; i++)
        {
            String line = lines[i - 1].trim();
            String stripped = line.replace("{", "").replace("}", "").trim();
            if (stripped.startsWith("//") || stripped.startsWith("/*"))
                return true;
        }
        return false;
    }
}
