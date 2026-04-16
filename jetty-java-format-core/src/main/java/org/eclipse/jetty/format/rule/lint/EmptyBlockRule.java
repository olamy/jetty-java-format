package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.TryStmt;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Checks that empty blocks for try, finally, if, else, and switch contain text (a comment).
 * Equivalent to Checkstyle's EmptyBlock with option TEXT.
 */
public class EmptyBlockRule implements LintRule
{
    @Override
    public String name()
    {
        return "EmptyBlock";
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

            // Check try blocks
            cu.findAll(TryStmt.class).forEach(tryStmt ->
            {
                checkBlock(tryStmt.getTryBlock(), "try", filename, source, lines, suppressions, errors);
                tryStmt.getFinallyBlock().ifPresent(finallyBlock ->
                    checkBlock(finallyBlock, "finally", filename, source, lines, suppressions, errors));
            });

            // Check if/else blocks
            cu.findAll(IfStmt.class).forEach(ifStmt ->
            {
                Statement thenStmt = ifStmt.getThenStmt();
                if (thenStmt instanceof BlockStmt block)
                {
                    checkBlock(block, "if", filename, source, lines, suppressions, errors);
                }
                ifStmt.getElseStmt().ifPresent(elseStmt ->
                {
                    if (elseStmt instanceof BlockStmt block)
                    {
                        checkBlock(block, "else", filename, source, lines, suppressions, errors);
                    }
                });
            });

            // Check switch entries with empty statement lists
            cu.findAll(SwitchEntry.class).forEach(entry ->
            {
                if (entry.getStatements().isEmpty() && !entry.getLabels().isEmpty())
                {
                    int line = entry.getBegin().map(pos -> pos.line).orElse(0);
                    if (line > 0 && !suppressions.isSuppressed(line, name()))
                    {
                        // Check if there's a comment in the source between this case and next
                        if (!hasTextInBlock(source, lines, line, line + 1))
                        {
                            errors.add(new LintError(filename, line, name(),
                                "Empty switch case must contain a comment or statement"));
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

    private void checkBlock(BlockStmt block, String blockType, String filename,
                            String source, String[] lines,
                            SuppressionTracker suppressions, List<LintError> errors)
    {
        if (block.getStatements().isEmpty())
        {
            int startLine = block.getBegin().map(pos -> pos.line).orElse(0);
            int endLine = block.getEnd().map(pos -> pos.line).orElse(0);
            if (startLine > 0 && !suppressions.isSuppressed(startLine, name()))
            {
                if (!hasTextInBlock(source, lines, startLine, endLine))
                {
                    errors.add(new LintError(filename, startLine, name(),
                        "Empty %s block must contain a comment".formatted(blockType)));
                }
            }
        }
    }

    /**
     * Check if there is any non-whitespace text (comment) between the opening and closing braces.
     */
    private boolean hasTextInBlock(String source, String[] lines, int startLine, int endLine)
    {
        for (int i = startLine; i < endLine && i <= lines.length; i++)
        {
            String line = lines[i - 1].trim();
            // Strip the braces themselves and check for remaining content
            String stripped = line.replace("{", "").replace("}", "").trim();
            if (!stripped.isEmpty())
                return true;
        }
        return false;
    }
}
