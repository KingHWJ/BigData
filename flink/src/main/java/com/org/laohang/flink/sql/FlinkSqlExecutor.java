package com.org.laohang.flink.sql;

import org.apache.flink.table.api.TableEnvironment;
import org.apache.flink.table.api.TableResult;

public final class FlinkSqlExecutor {

    private final TableEnvironment tableEnvironment;

    private FlinkSqlExecutor(TableEnvironment tableEnvironment) {
        this.tableEnvironment = tableEnvironment;
    }

    public static FlinkSqlExecutor batch() {
        return new FlinkSqlExecutor(FlinkSqlEnvironment.createBatchEnvironment());
    }

    public TableResult execute(String sql) {
        return tableEnvironment.executeSql(sql);
    }

    public void executeAndPrint(String sql) {
        execute(sql).print();
    }
}
