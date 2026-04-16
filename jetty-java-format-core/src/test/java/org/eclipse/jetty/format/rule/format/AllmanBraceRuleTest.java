package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertSame;

class AllmanBraceRuleTest
{
    private final AllmanBraceRule rule = new AllmanBraceRule();
    private final SuppressionTracker noSuppressions = SuppressionTracker.parse("");

    @Test
    void testAlreadyAllmanIsUnchanged()
    {
        String source = """
            public class Foo
            {
                public void bar()
                {
                    int x = 1;
                }
            }
            """;
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testKnrClassBraceMovedToNewLine()
    {
        String source = "public class Foo {\n}";
        String expected = "public class Foo\n{\n}";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testKnrMethodBraceMovedToNewLine()
    {
        String source = "    public void bar() {\n    }";
        String expected = "    public void bar()\n    {\n    }";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testKnrIfBraceMovedToNewLine()
    {
        String source = "    if (x > 0) {\n        return;\n    }";
        String expected = "    if (x > 0)\n    {\n        return;\n    }";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testSingleLineBlockPreserved()
    {
        String source = "if (x) { return; }";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testArrayInitializerPreserved()
    {
        String source = "int[] arr = {1, 2, 3};";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testArrayInitializerWithNewPreserved()
    {
        String source = "int[] arr = new int[] {1, 2, 3};";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testBraceInStringLiteralIgnored()
    {
        String source = "String s = \"Hello { world}\";";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testSuppressedBraceNotMoved()
    {
        String source = """
            // @checkstyle-disable-check : LeftCurly
            public class Foo {
            }
            """;
        assertSame(source, rule.format(source, SuppressionTracker.parse(source)));
    }

    @Test
    void testFormatterOffPreservesBrace()
    {
        String source = """
            // @formatter:off
            public class Foo {
            }
            // @formatter:on
            """;
        assertSame(source, rule.format(source, SuppressionTracker.parse(source)));
    }
}
