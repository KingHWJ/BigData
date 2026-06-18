package com.org.laohang.flink.sql;

import org.apache.flink.table.api.TableResult;
import org.apache.flink.types.Row;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class FlinkSqlExecutorTest {

    @Test
    public void executeShouldReturnFunctionQueryResult() throws Exception {
        FlinkSqlExecutor executor = FlinkSqlExecutor.batch();

        TableResult result = executor.execute(
                "select " +
                        "upper('abc') as upper_val, " +
                        "concat('hello', '_', 'flink') as concat_val"
        );

        List<Row> rows = collectRows(result);
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("ABC", rows.get(0).getField(0));
        Assert.assertEquals("hello_flink", rows.get(0).getField(1));
    }

    @Test
    public void executeShouldSupportTimestampAddFunction() throws Exception {
        FlinkSqlExecutor executor = FlinkSqlExecutor.batch();

        TableResult result = executor.execute(
                "select " +
                        "timestampadd(day, -1, timestamp '2026-06-18 10:00:00') as previous_day"
        );

        List<Row> rows = collectRows(result);
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("2026-06-17T10:00", rows.get(0).getField(0).toString());
    }

    private List<Row> collectRows(TableResult result) throws Exception {
        List<Row> rows = new ArrayList<>();
        try (org.apache.flink.util.CloseableIterator<Row> iterator = result.collect()) {
            while (iterator.hasNext()) {
                rows.add(iterator.next());
            }
        }
        return rows;
    }
}
