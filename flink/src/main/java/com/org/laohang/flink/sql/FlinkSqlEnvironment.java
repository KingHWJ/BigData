package com.org.laohang.flink.sql;

import org.apache.flink.table.api.EnvironmentSettings;
import org.apache.flink.table.api.TableEnvironment;

public final class FlinkSqlEnvironment {

    private FlinkSqlEnvironment() {
    }

    public static TableEnvironment createBatchEnvironment() {
        EnvironmentSettings settings = EnvironmentSettings
                .newInstance()
                .inBatchMode()
                .build();

        return TableEnvironment.create(settings);
    }
}
