package org.eclipse.jetty.format.rule.format;

import org.eclipse.jetty.format.SuppressionTracker;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertSame;

class TabToSpacesRuleTest
{
    private final TabToSpacesRule rule = new TabToSpacesRule();
    private final SuppressionTracker noSuppressions = SuppressionTracker.parse("");

    @Test
    void testNoTabs()
    {
        String source = "public class Foo {\n}\n";
        assertSame(source, rule.format(source, noSuppressions));
    }

    @Test
    void testTabAtStartOfLine()
    {
        String source = "\tpublic class Foo {}";
        String expected = "    public class Foo {}";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testMultipleTabs()
    {
        String source = "\t\tint x = 1;";
        String expected = "        int x = 1;";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }

    @Test
    void testTabInMiddleOfLine()
    {
        String source = "int\tx = 1;";
        // Tab at column 3 -> next tab stop at column 4 -> 1 space
        String expected = "int x = 1;";
        assertThat(rule.format(source, noSuppressions), equalTo(expected));
    }
}
