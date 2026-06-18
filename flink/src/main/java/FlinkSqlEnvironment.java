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

        return TableEnvironment.create(settings);
    }
}
