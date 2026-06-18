# Flink SQL 本地函数验证

本模块提供一个轻量的本地 Flink SQL 执行入口，用来验证 Flink 内置函数、自定义函数和简单查询。

## 在测试类中执行 SQL

测试代码不需要重复创建 `EnvironmentSettings` 和 `TableEnvironment`，统一使用 `FlinkSqlExecutor`：

```java
FlinkSqlExecutor.batch().executeAndPrint(
        "select upper('abc') as upper_val"
);
```

当前默认使用 Batch 模式，适合本地函数验证和有限结果集查询。

## 启动本地 SQL 终端

在项目根目录执行：

```bash
mvn -pl flink exec:java
```

也可以显式指定入口类：

```bash
mvn -pl flink exec:java -Dexec.mainClass=FlinkSqlTerminal
```

启动后输入 Flink SQL，以分号结尾执行：

```sql
select upper('abc'), concat('hello', '_', 'flink');
```

支持多行输入：

```sql
select
  timestampadd(day, -1, current_timestamp);
```

输入 `exit`、`exit;`、`quit` 或 `quit;` 退出。

## 第一版范围

- 默认 Batch 模式。
- 支持多行输入和分号执行。
- 单条 SQL 执行失败时打印错误并继续会话。
- 代码保持 Java 8 语法；本地环境会关闭 Flink ClosureCleaner，避免 Java 17+ 运行时触发 JDK 模块反射限制。
- 暂不实现官方 Flink SQL Client 的历史命令、自动补全、完整会话命令和 Streaming 长跑作业管理。
