package org.eclipse.jetty.format;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertSame;

class JettyJavaFormatTest
{
    private final JettyJavaFormat formatter = new JettyJavaFormat();

    @Test
    void testNullReturnsNull()
    {
        assertSame(null, formatter.format(null));
    }

    @Test
    void testEmptyReturnsEmpty()
    {
        assertSame("", formatter.format(""));
    }

    @Test
    void testAlreadyFormattedIsUnchanged()
    {
        // Source following all Jetty conventions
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
        assertThat(formatter.format(source), equalTo(source));
    }

    @Test
    void testIdempotent()
    {
        String source = """
            package org.example;
            public class Foo {
            \tprivate int bar;
            }
            """;
        String once = formatter.format(source);
        String twice = formatter.format(once);
        assertThat(twice, equalTo(once));
    }

    @Test
    void testFormatterOffRespected()
    {
        String source = """
            // @formatter:off
            public class Foo {
            \tint x;
            }
            // @formatter:on
            """;
        // The tab rule doesn't check suppressions per-line (it's a file-level rule),
        // but the brace rule should be suppressed
        String result = formatter.format(source);
        // Brace should NOT be moved since @formatter:off is active
        assertThat(result.contains("Foo {"), equalTo(true));
    }
}
