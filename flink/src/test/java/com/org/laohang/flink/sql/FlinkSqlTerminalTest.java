package com.org.laohang.flink.sql;

import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FlinkSqlTerminalTest {

    @Test
    public void runShouldExecuteCompletedStatementsUntilExit() {
        List<String> statements = new ArrayList<>();
        FlinkSqlTerminal terminal = new FlinkSqlTerminal(statements::add);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        terminal.run(
                new StringReader(
                        "select upper('abc');\n" +
                                "exit;\n" +
                                "select 'ignored';\n"
                ),
                new PrintStream(output, true)
        );

        Assert.assertEquals(Arrays.asList("select upper('abc')"), statements);
        Assert.assertTrue(output.toString().contains("flink-sql>"));
    }

    @Test
    public void runShouldSupportMultilineStatement() {
        List<String> statements = new ArrayList<>();
        FlinkSqlTerminal terminal = new FlinkSqlTerminal(statements::add);

        terminal.run(
                new StringReader(
                        "select\n" +
                                "concat('hello', '_', 'flink');\n" +
                                "quit\n"
                ),
                new PrintStream(new ByteArrayOutputStream(), true)
        );

        Assert.assertEquals(
                Arrays.asList("select\nconcat('hello', '_', 'flink')"),
                statements
        );
    }

    @Test
    public void runShouldStopWhenExitAppearsAfterCompletedStatement() {
        List<String> statements = new ArrayList<>();
        FlinkSqlTerminal terminal = new FlinkSqlTerminal(statements::add);

        terminal.run(
                new StringReader(
                        "select upper('abc'); exit;\n" +
                                "select 'ignored';\n"
                ),
                new PrintStream(new ByteArrayOutputStream(), true)
        );

        Assert.assertEquals(Arrays.asList("select upper('abc')"), statements);
    }

    @Test
    public void runShouldContinueAfterStatementFailure() throws Exception {
        List<String> statements = new ArrayList<>();
        FlinkSqlTerminal terminal = new FlinkSqlTerminal(statement -> {
            statements.add(statement);
            if ("select broken".equals(statement)) {
                throw new RuntimeException("boom");
            }
        });
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        terminal.run(
                new StringReader(
                        "select broken;\n" +
                                "select upper('abc');\n" +
                                "exit\n"
                ),
                new PrintStream(output, true, StandardCharsets.UTF_8.name())
        );

        Assert.assertEquals(
                Arrays.asList("select broken", "select upper('abc')"),
                statements
        );
        Assert.assertTrue(output.toString(StandardCharsets.UTF_8.name()).contains("执行失败"));
    }
}
