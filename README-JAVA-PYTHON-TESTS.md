# Java / Python 独立验收验证记录

验证日期：2026-12-17（Asia/Shanghai）。这是隔离测试夹具的执行记录，不代表任何用户作答已经通过。

## 实际结果

| 模式 | Java | Python | 合计 |
| --- | ---: | ---: | ---: |
| 参考实现执行独立断言，退出码 0 | 22/22 | 14/14 | 36/36 |
| starter 空实现执行同样断言，退出码 1，被正确拒绝 | 22/22 | 14/14 | 36/36 |

测试资产通过 javac 编译。随后通过测试专用 `FixtureExport --stack Java` / `--stack Python` 导出参考夹具，逐题执行 `python run_acceptance.py`。再以 `--starter` 导出空实现，执行相同 36 题确认全部失败。最后重新导出参考夹具，未把重新导出的状态伪装成重新执行：`FIXTURE-STATE.txt` 仍为 `EXPORTED_NOT_EXECUTED`。

运行环境：IntelliJ IDEA 2026.3.1 随附 JBR/JDK，以及 DSH primary runtime 随附 Python。为子进程显式配置 `JAVA_HOME`、`PATH`、`SystemRoot` 和临时目录。Java/Python 不需下载第三方测试依赖。

完整逐题退出码、stdout、stderr 位于本次工作目录的：

- `build/java-python-acceptance-results.json`：36 个参考实现的真实执行日志。
- `build/java-python-starter-results.json`：36 个 starter 的真实拒绝日志。

这些 build 日志可能不包含在源码发布包中；本说明保留结果与范围。测试专用参考导出不属于用户生成流程：正式 `run_acceptance.py` 只读取当前实现，不读取答案、不修复或注入实现，并在临时目录编译运行。

## 范围及限制

- 每题均有业务结果和边界/失败场景断言，不只做编译冒烟。
- Java 的部分预期失败辅助断言接受任意 `Exception`，尚未逐一锁定精确异常类型。
- Java HTTP 使用本地服务器验证 200、500、空响应；本轮未覆盖超时路径。
- 并发库存与计数实际运行了竞争测试，但压力测试不是线程安全的形式化证明。
- Python asyncio 验证限流、超时和取消后任务退出；不代表外部服务与生产负载均已验证。
- starter 全部被拒绝只能证明本轮空实现不会假通过，不能证明任意错误实现都会被识别。
- 本说明仅报告 Java 22 题、Python 14 题。C/Go 工具链和 Spring/Vue 框架验证不在本记录范围，不能据此宣称全 95 题已执行通过。
