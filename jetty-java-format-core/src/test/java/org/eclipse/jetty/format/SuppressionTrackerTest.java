package org.eclipse.jetty.format;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuppressionTrackerTest
{
    @Test
    void testNoSuppressions()
    {
        SuppressionTracker tracker = SuppressionTracker.parse("public class Foo {}");
        assertFalse(tracker.isSuppressed(1, "LeftCurly"));
    }

    @Test
    void testCheckstyleDisable()
    {
        String source = """
            // @checkstyle-disable-check : LeftCurly
            public class Foo {
            }
            // @checkstyle-enable-check : LeftCurly
            """;
        SuppressionTracker tracker = SuppressionTracker.parse(source);
        assertTrue(tracker.isSuppressed(2, "LeftCurly"));
        assertTrue(tracker.isSuppressed(3, "LeftCurly"));
        assertFalse(tracker.isSuppressed(5, "LeftCurly"));
    }

    @Test
    void testCheckSuffix()
    {
        String source = """
            // @checkstyle-disable-check : LeftCurlyCheck
            public class Foo {
            }
            """;
        SuppressionTracker tracker = SuppressionTracker.parse(source);
        // Should match without Check suffix
        assertTrue(tracker.isSuppressed(2, "LeftCurly"));
    }

    @Test
    void testFormatterOff()
    {
        String source = """
            // @formatter:off
            public class Foo {
            }
            // @formatter:on
            public class Bar
            {
            }
            """;
        SuppressionTracker tracker = SuppressionTracker.parse(source);
        assertTrue(tracker.isSuppressed(2, "LeftCurly"));
        assertTrue(tracker.isFormattingSuppressed(2));
        assertFalse(tracker.isSuppressed(5, "LeftCurly"));
        assertFalse(tracker.isFormattingSuppressed(5));
    }

    @Test
    void testUnclosedSuppression()
    {
        String source = """
            // @checkstyle-disable-check : LeftCurly
            public class Foo {
            }
            """;
        SuppressionTracker tracker = SuppressionTracker.parse(source);
        // Should extend to end of file
        assertTrue(tracker.isSuppressed(2, "LeftCurly"));
        assertTrue(tracker.isSuppressed(3, "LeftCurly"));
    }

    @Test
    void testDifferentRuleNotSuppressed()
    {
        String source = """
            // @checkstyle-disable-check : LeftCurly
            public class Foo {
            }
            """;
        SuppressionTracker tracker = SuppressionTracker.parse(source);
        assertFalse(tracker.isSuppressed(2, "WhitespaceAfter"));
    }

    @Test
    void testNormalizeRuleName()
    {
        assert SuppressionTracker.normalizeRuleName("LeftCurly").equals("LeftCurly");
        assert SuppressionTracker.normalizeRuleName("LeftCurlyCheck").equals("LeftCurly");
    }
}
