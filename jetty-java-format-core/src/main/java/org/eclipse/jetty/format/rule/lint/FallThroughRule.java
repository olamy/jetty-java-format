package org.eclipse.jetty.format.rule.lint;

import java.util.ArrayList;
import java.util.List;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.stmt.BreakStmt;
import com.github.javaparser.ast.stmt.ContinueStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.github.javaparser.ast.stmt.YieldStmt;
import org.eclipse.jetty.format.LintError;
import org.eclipse.jetty.format.SuppressionTracker;
import org.eclipse.jetty.format.rule.LintRule;

/**
 * Detects switch case fall-through: a case with statements but no break, return,
 * throw, continue, yield, or fall-through comment before the next case.
 * Equivalent to Checkstyle's FallThrough.
 */
public class FallThroughRule implements LintRule
{
    @Override
    public String name()
    {
        return "FallThrough";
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

            cu.findAll(SwitchStmt.class).forEach(switchStmt ->
            {
                NodeList<SwitchEntry> entries = switchStmt.getEntries();
                for (int i = 0; i < entries.size() - 1; i++)
                {
                    SwitchEntry entry = entries.get(i);
                    SwitchEntry nextEntry = entries.get(i + 1);

                    // Skip empty cases (grouping multiple case labels)
                    if (entry.getStatements().isEmpty())
                        continue;

                    // Check if the last statement is a terminating statement
                    if (!hasTerminatingStatement(entry))
                    {
                        // Check for a fall-through comment between this entry and the next
                        int entryEnd = entry.getEnd().map(pos -> pos.line).orElse(0);
                        int nextStart = nextEntry.getBegin().map(pos -> pos.line).orElse(0);

                        if (entryEnd > 0 && nextStart > 0 &&
                            !hasFallThroughComment(lines, entryEnd, nextStart))
                        {
                            int line = nextEntry.getBegin().map(pos -> pos.line).orElse(0);
                            if (line > 0 && !suppressions.isSuppressed(line, name()))
                            {
                                errors.add(new LintError(filename, line, name(),
                                    "Fall-through from previous switch case without break, " +
                                        "return, throw, continue, or fall-through comment"));
                            }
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

    private boolean hasTerminatingStatement(SwitchEntry entry)
    {
        List<Statement> stmts = entry.getStatements();
        if (stmts.isEmpty())
            return false;

        Statement last = stmts.get(stmts.size() - 1);
        return containsTerminator(last);
    }

    private boolean containsTerminator(Statement stmt)
    {
        if (stmt instanceof BreakStmt ||
            stmt instanceof ReturnStmt ||
            stmt instanceof ThrowStmt ||
            stmt instanceof ContinueStmt ||
            stmt instanceof YieldStmt)
        {
            return true;
        }
        // Check nested blocks for terminators
        return !stmt.findAll(BreakStmt.class).isEmpty() ||
            !stmt.findAll(ReturnStmt.class).isEmpty() ||
            !stmt.findAll(ThrowStmt.class).isEmpty() ||
            !stmt.findAll(ContinueStmt.class).isEmpty() ||
            !stmt.findAll(YieldStmt.class).isEmpty();
    }

    private boolean hasFallThroughComment(String[] lines, int fromLine, int toLine)
    {
        for (int i = fromLine - 1; i < toLine && i < lines.length; i++)
        {
            String trimmed = lines[i].trim().toLowerCase();
            if (trimmed.contains("fall") && trimmed.contains("through"))
                return true;
            if (trimmed.contains("fallthrough"))
                return true;
            if (trimmed.contains("falls through"))
                return true;
        }
        return false;
    }
}
