import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * SQL 语句拆分器。
 *
 * <p>终端按行读取输入，这里负责按字符串外层分号拆出可执行 SQL，并保留未输入完成的尾巴。
 */
public final class SqlStatementSplitter {

    private SqlStatementSplitter() {
    }

    /**
     * 按分号拆分 SQL。字符串字面量里的分号不会触发拆分。
     */
    public static SplitResult split(String sqlText) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;

        for (int i = 0; i < sqlText.length(); i++) {
            char currentChar = sqlText.charAt(i);

            if (currentChar == '\'') {
                current.append(currentChar);

                // SQL 字符串中两个单引号表示转义，不应该切换字符串状态。
                if (inSingleQuote && i + 1 < sqlText.length() && sqlText.charAt(i + 1) == '\'') {
                    current.append(sqlText.charAt(i + 1));
                    i++;
                    continue;
                }

                inSingleQuote = !inSingleQuote;
                continue;
            }

            if (currentChar == ';' && !inSingleQuote) {
                addStatementIfNotBlank(statements, current);
                current.setLength(0);
                continue;
            }

            current.append(currentChar);
        }

        return new SplitResult(statements, current.toString().trim());
    }

    /**
     * 判断是否为终端退出命令，支持带或不带分号。
     */
    public static boolean isExitCommand(String statement) {
        String normalized = statement.trim();
        if (normalized.endsWith(";")) {
            normalized = normalized.substring(0, normalized.length() - 1).trim();
        }

        normalized = normalized.toLowerCase(Locale.ROOT);
        return "exit".equals(normalized) || "quit".equals(normalized);
    }

    private static void addStatementIfNotBlank(List<String> statements, StringBuilder current) {
        String statement = current.toString().trim();
        if (!statement.isEmpty()) {
            statements.add(statement);
        }
    }

    public static final class SplitResult {
        private final List<String> statements;
        private final String remainder;

        private SplitResult(List<String> statements, String remainder) {
            // 对外返回不可变列表，防止调用方误改拆分结果。
            this.statements = Collections.unmodifiableList(new ArrayList<>(statements));
            this.remainder = remainder;
        }

        public List<String> getStatements() {
            return statements;
        }

        public String getRemainder() {
            return remainder;
        }
    }
}
