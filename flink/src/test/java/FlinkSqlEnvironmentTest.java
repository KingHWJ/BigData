import org.apache.flink.api.common.ExecutionConfig;
import org.apache.flink.configuration.PipelineOptions;
import org.apache.flink.table.api.TableEnvironment;
import org.junit.Assert;
import org.junit.Test;

public class FlinkSqlEnvironmentTest {

    @Test
    public void createBatchEnvironmentShouldDisableClosureCleaner() {
        TableEnvironment tableEnvironment = FlinkSqlEnvironment.createBatchEnvironment();

        Assert.assertEquals(
                ExecutionConfig.ClosureCleanerLevel.NONE,
                tableEnvironment.getConfig().get(PipelineOptions.CLOSURE_CLEANER_LEVEL)
        );
    }
}
