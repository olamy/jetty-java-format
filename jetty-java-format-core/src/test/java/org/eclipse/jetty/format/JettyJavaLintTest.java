package org.eclipse.jetty.format;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

class JettyJavaLintTest
{
    private final JettyJavaLint linter = new JettyJavaLint();

    @Test
    void testCleanCodeHasNoViolations()
    {
        String source = """
            package org.example;

            import java.util.List;

            public class Foo
            {
                private int bar;

                public int getBar()
                {
                    return bar;
                }
            }
            """;
        List<LintError> errors = linter.lint(source, "Foo.java");
        assertThat(errors, is(empty()));
    }

    @Test
    void testStarImportDetected()
    {
        String source = """
            package org.example;

            import java.util.*;

            public class Foo
            {
            }
            """;
        List<LintError> errors = linter.lint(source, "Foo.java");
        assertThat(errors, hasSize(1));
        assertThat(errors.get(0).rule(), is("AvoidStarImport"));
    }

    @Test
    void testUpperEllViolation()
    {
        String source = """
            package org.example;

            public class Foo
            {
                long x = 100l;
            }
            """;
        List<LintError> errors = linter.lint(source, "Foo.java");
        boolean hasUpperEll = errors.stream()
            .anyMatch(e -> e.rule().equals("UpperEll"));
        assertThat(hasUpperEll, is(true));
    }

    @Test
    void testNullReturnsEmpty()
    {
        assertThat(linter.lint(null, "Foo.java"), is(empty()));
    }

    @Test
    void testEmptyReturnsEmpty()
    {
        assertThat(linter.lint("", "Foo.java"), is(empty()));
    }
}
