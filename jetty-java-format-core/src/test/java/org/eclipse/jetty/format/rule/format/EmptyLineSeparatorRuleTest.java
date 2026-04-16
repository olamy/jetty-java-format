package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertSame;

class EmptyLineSeparatorRuleTest
{
    private final EmptyLineSeparatorRule rule = new EmptyLineSeparatorRule();
    private final SuppressionTracker noSuppressions = SuppressionTracker.parse("");

    @Test
    void testSingleBlankLinePreserved()
    {
        String source = "class Foo\n{\n\n    int x;\n}\n";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testMultipleBlankLinesCollapsed()
    {
        String source = "class Foo\n{\n\n\n\n    int x;\n}\n";
        String expected = "class Foo\n{\n\n    int x;\n}\n";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testThreeBlankLinesCollapsedToOne()
    {
        String source = "int a;\n\n\n\nint b;\n";
        String expected = "int a;\n\nint b;\n";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }
}
