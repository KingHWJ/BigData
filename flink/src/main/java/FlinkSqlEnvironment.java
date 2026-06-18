import org.apache.flink.api.common.ExecutionConfig;
import org.apache.flink.configuration.PipelineOptions;
import org.apache.flink.table.api.EnvironmentSettings;
import org.apache.flink.table.api.TableEnvironment;

/**
 * 本地 Flink SQL 环境工厂。
 *
 * <p>当前默认使用 Batch 模式，便于本地函数验证和有限结果集查询。
 */
public final class FlinkSqlEnvironment {

    private FlinkSqlEnvironment() {
    }

    /**
     * 创建 Batch TableEnvironment，统一收口环境初始化逻辑。
     */
    public static TableEnvironment createBatchEnvironment() {
        EnvironmentSettings settings = EnvironmentSettings
                .newInstance()
                .inBatchMode()
                .build();

        TableEnvironment tableEnvironment = TableEnvironment.create(settings);

        // Flink 1.16 默认会递归清理闭包；在 Java 17+ 下可能触发 JDK 模块反射限制。
        tableEnvironment.getConfig().set(
                PipelineOptions.CLOSURE_CLEANER_LEVEL,
                ExecutionConfig.ClosureCleanerLevel.NONE
        );

        return tableEnvironment;
    }
}
