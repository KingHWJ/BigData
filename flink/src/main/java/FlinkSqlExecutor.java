import org.apache.flink.table.api.TableEnvironment;
import org.apache.flink.table.api.TableResult;

/**
 * Flink SQL 执行器。
 *
 * <p>所有测试类和终端入口都复用这里，避免每个函数验证都重复创建本地 Flink 环境。
 */
public final class FlinkSqlExecutor {

    private final TableEnvironment tableEnvironment;

    private FlinkSqlExecutor(TableEnvironment tableEnvironment) {
        this.tableEnvironment = tableEnvironment;
    }

    public static FlinkSqlExecutor batch() {
        return new FlinkSqlExecutor(FlinkSqlEnvironment.createBatchEnvironment());
    }

    /**
     * 执行一条完整 Flink SQL，调用方负责保证传入内容已经按分号拆成单条语句。
     */
    public TableResult execute(String sql) {
        return tableEnvironment.executeSql(sql);
    }

    /**
     * 适合本地调试和函数验证，直接把 Flink 查询结果打印到控制台。
     */
    public void executeAndPrint(String sql) {
        execute(sql).print();
    }
}
