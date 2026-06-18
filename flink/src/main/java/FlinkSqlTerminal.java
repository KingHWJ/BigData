import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 本地 Flink SQL 终端入口。
 *
 * <p>第一版只做轻量交互：按行读取输入、用分号识别完整 SQL、交给共享执行器输出结果。
 */
public final class FlinkSqlTerminal {

    private static final String PROMPT = "flink-sql> ";
    private static final Set<String> SQL_START_KEYWORDS = new HashSet<>(Arrays.asList(
            "select", "with", "values", "insert", "create", "drop", "alter", "use",
            "show", "describe", "desc", "explain", "set", "reset", "call"
    ));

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

                if (buffer.length() == 0 && shouldIgnoreIncompleteLine(line)) {
                    output.println("忽略无效输入：" + line.trim());
                    printPrompt(output);
                    continue;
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

    private boolean shouldIgnoreIncompleteLine(String line) {
        String statement = line.trim();
        if (statement.isEmpty() || statement.endsWith(";")) {
            return false;
        }

        return !startsWithSqlKeyword(statement);
    }

    private boolean startsWithSqlKeyword(String statement) {
        String normalized = statement.toLowerCase(Locale.ROOT);
        for (String keyword : SQL_START_KEYWORDS) {
            if (normalized.equals(keyword) || normalized.startsWith(keyword + " ")
                    || normalized.startsWith(keyword + "\t")) {
                return true;
            }
        }
        return false;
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
    // 测试中替换真实 Flink 执行器，避免终端交互测试依赖 Flink 运行时。
    void execute(String statement) throws Exception;
}
