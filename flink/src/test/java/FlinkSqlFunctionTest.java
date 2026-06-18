import org.apache.flink.table.api.EnvironmentSettings;
import org.apache.flink.table.api.TableEnvironment;
import org.apache.flink.table.api.TableResult;
import org.junit.Test;

public class FlinkSqlFunctionTest {
    public static void main(String[] args) {
        EnvironmentSettings settings = EnvironmentSettings
                .newInstance()
                .inBatchMode()
                .build();

        TableEnvironment tEnv = TableEnvironment.create(settings);

        TableResult result = tEnv.executeSql(
                "select " +
                        " upper('abc') as upper_val, " +
                        " concat('hello', '_', 'flink') as concat_val, " +
                        " current_date as dt "
        );

        result.print();
    }

    @Test
    public void TimeStampAddTest(){
        EnvironmentSettings settings = EnvironmentSettings
                .newInstance()
                .inBatchMode()
                .build();

        TableEnvironment tEnv = TableEnvironment.create(settings);

        TableResult result = tEnv.executeSql(
                "select " +
                        " CURRENT_TIMESTAMP as now_timestamp" +
                        " ,timestampadd(day,-1,CURRENT_TIMESTAMP)  "
        );

        result.print();
    }
}
