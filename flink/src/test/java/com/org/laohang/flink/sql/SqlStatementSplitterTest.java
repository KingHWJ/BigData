package com.org.laohang.flink.sql;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

public class SqlStatementSplitterTest {

    @Test
    public void splitShouldReturnCompleteStatementsAndRemainder() {
        SqlStatementSplitter.SplitResult result = SqlStatementSplitter.split(
                "select upper('abc');\n" +
                        "select concat('hello', '_', 'flink');\n" +
                        "select current_date"
        );

        Assert.assertEquals(
                Arrays.asList(
                        "select upper('abc')",
                        "select concat('hello', '_', 'flink')"
                ),
                result.getStatements()
        );
        Assert.assertEquals("select current_date", result.getRemainder());
    }

    @Test
    public void splitShouldIgnoreSemicolonInsideStringLiteral() {
        SqlStatementSplitter.SplitResult result = SqlStatementSplitter.split(
                "select 'hello;flink' as v;\n" +
                        "select 'it''s;ok' as v;"
        );

        Assert.assertEquals(
                Arrays.asList(
                        "select 'hello;flink' as v",
                        "select 'it''s;ok' as v"
                ),
                result.getStatements()
        );
        Assert.assertEquals("", result.getRemainder());
    }

    @Test
    public void isExitCommandShouldMatchExitAndQuitWithOptionalSemicolon() {
        Assert.assertTrue(SqlStatementSplitter.isExitCommand("exit"));
        Assert.assertTrue(SqlStatementSplitter.isExitCommand("exit;"));
        Assert.assertTrue(SqlStatementSplitter.isExitCommand("quit"));
        Assert.assertTrue(SqlStatementSplitter.isExitCommand("quit;"));
        Assert.assertFalse(SqlStatementSplitter.isExitCommand("select 'exit';"));
    }
}
