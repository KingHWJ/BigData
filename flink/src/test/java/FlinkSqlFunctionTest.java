import com.org.laohang.flink.sql.FlinkSqlExecutor;
import org.junit.Test;

public class FlinkSqlFunctionTest {
    public static void main(String[] args) {
        // 函数验证只保留 SQL 本身，本地 Flink 环境由执行器统一创建。
        FlinkSqlExecutor.batch().executeAndPrint(
                "select " +
                        " upper('abc') as upper_val, " +
                        " concat('hello', '_', 'flink') as concat_val, " +
                        " current_date as dt "
        );
    }

    @Test
    public void TimeStampAddTest() {
        FlinkSqlExecutor.batch().executeAndPrint(
                "select " +
                        " CURRENT_TIMESTAMP as now_timestamp" +
                        " ,timestampadd(day,-1,CURRENT_TIMESTAMP)  "
        );
    }
}
