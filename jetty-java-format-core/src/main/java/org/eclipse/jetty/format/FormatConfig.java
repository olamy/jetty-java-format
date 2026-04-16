package org.eclipse.jetty.format;

/**
 * Configuration for the Jetty Java Format engine.
 */
public class FormatConfig
{
    private int tabSize = 4;

    public int getTabSize()
    {
        return tabSize;
    }

    public FormatConfig setTabSize(int tabSize)
    {
        this.tabSize = tabSize;
        return this;
    }
}
