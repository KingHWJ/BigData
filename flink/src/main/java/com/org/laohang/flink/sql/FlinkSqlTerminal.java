package com.org.laohang.flink.sql;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public final class FlinkSqlTerminal {

    private static final String PROMPT = "flink-sql> ";

    private final SqlStatementRunner statementRunner;

    public FlinkSqlTerminal() {
        FlinkSqlExecutor executor = FlinkSqlExecutor.batch();
        this.statementRunner = executor::executeAndPrint;
    }

    FlinkSqlTerminal(SqlStatementRunner statementRunner) {
        this.statementRunner = statementRunner;
    }

    public static void main(String[] args) {
        new FlinkSqlTerminal().run();
    }

    public void run() {
        run(new InputStreamReader(System.in, StandardCharsets.UTF_8), System.out);
    }

    void run(Reader input, PrintStream output) {
        BufferedReader reader = new BufferedReader(input);
        StringBuilder buffer = new StringBuilder();

        output.println("输入 Flink SQL，以分号结尾执行；输入 exit 或 quit 退出。");
        printPrompt(output);

        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (buffer.length() == 0 && SqlStatementSplitter.isExitCommand(line)) {
                    output.println("bye");
                    return;
                }

                buffer.append(line).append('\n');
                SqlStatementSplitter.SplitResult splitResult = SqlStatementSplitter.split(buffer.toString());
                if (!executeStatements(splitResult, output)) {
                    return;
                }

                buffer.setLength(0);
                buffer.append(splitResult.getRemainder());
                if (buffer.length() > 0) {
                    buffer.append('\n');
                }

                printPrompt(output);
            }
        } catch (IOException e) {
            output.println("读取终端输入失败：" + e.getMessage());
        }
    }

    private boolean executeStatements(SqlStatementSplitter.SplitResult splitResult, PrintStream output) {
        for (String statement : splitResult.getStatements()) {
            if (SqlStatementSplitter.isExitCommand(statement)) {
                output.println("bye");
                return false;
            }

            try {
                statementRunner.execute(statement);
            } catch (Exception e) {
                output.println("执行失败：" + e.getMessage());
            }
        }

        return true;
    }

    private void printPrompt(PrintStream output) {
        output.print(PROMPT);
        output.flush();
    }
}

@FunctionalInterface
interface SqlStatementRunner {
    void execute(String statement) throws Exception;
}
