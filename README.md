# Project Coach 0.9.15-restored

由找回的 0.8.0 安装包反编译、修复并继续开发的恢复版；不是 0.9.10 源码的逐字备份，原安装包未改动。课程与参考实现来自历史包。

**下载**：[v0.9.15-restored](https://github.com/Great-Hyw/project-coach/releases/tag/v0.9.15-restored) · [全部版本](https://github.com/Great-Hyw/project-coach/releases)

## 安装

- 要求 IDEA 2026.3+（`since-build="263"`，不限上限），字节码 Java 21，JBR 21+ 可运行；插件 ID 仍为 `cn.projectcoach.idea`，可覆盖旧版。
- 设置 → 插件 → 齿轮 → 从磁盘安装，选 `dist/project-coach-0.9.15-restored.zip`，重启。
- 已改用 `FileEditorManager.requestOpenFile`，包名由源根相对路径推导，不再依赖已弃用的同步 API。

## 使用

- 右侧 Project Coach 选择方向 / 章节 / 知识点 / 难度，在项目源根内生成 `project_coach_practice/exercise_<UUID>`，不覆盖已有练习。
- 同一题重复生成会跨源根找到原练习并打开；兼容旧题 TASK 中的 ID，AI 题按内容去重。
- Java/Spring 源码与断言自动声明与路径匹配的包名；多个源根时弹窗选择，无源根时提示手选，不自动改项目结构。
- 清理先预览再删除；删到空容器会一并移除空目录，含其他练习或用户文件时保留。

## 题库

- 99 题：Java 22 / C 11 / Go 13 / Python 14 / Spring 24 / Vue 11，另含 4 道 Java 进阶题（重试、TTL 缓存、有界队列、文档索引），难度分 基础 / 进阶 / 挑战。
- 每题随附框架、参数与边界说明、参考答案与讲解、独立断言资产。参考答案正文只放可运行实现，要点另列「实现解释与边界」。
- Spring 题生成 `pom.xml` 并自动登记为 Maven 工程、触发导入，`org.springframework.*` 可直接解析；Maven 插件被禁用时手动右键 `pom.xml` → 添加为 Maven 项目。

## 验收

- 打开本题源码，点「运行本题独立断言验收」：自动定位题目与构建配置，语言不符即停。Java/Spring 用 JDK（Spring 另需 Maven/JUnit），C 用 C 编译器，Go 用 `go test`，Vue 用 Node/npm，仅 Python 用 Python。
- 只测当前实现，不读 `ANSWER.md`；缺依赖、编译失败、断言失败都不算通过。测试跑在临时目录，不改宿主工程。
- 报告固定写本题目录 `ACCEPTANCE-REPORT.md`，首行给 ✅/❌，日志折叠；重复验收覆盖同一文件，可在按钮右键清除。

## 依赖与边界

- Java 21+；Spring 另需 Maven 与首次联网；C 需 C11 编译器与 pthread；Go 1.22+ 与支持 race 的 C 工具链；Python 3.11+；Vue 需 Node 20.19+ 与 npm。`JAVA_HOME` / `CC` 可指定工具链。
- 本地执行不是沙箱，具备当前用户权限，可能读写文件、联网、起进程；仅运行可信代码，单次 300 秒、报告 64 KiB 上限。
- Spring 测试用隔离对象与 MockMvc，不证明真实 Kafka/Nacos/Redis/PostgreSQL 部署或端到端语义。

## AI

可选 AI 出题与评审：发送前可预览，只发当前文件与题目，不自动执行返回代码；仅持久化 HTTPS 地址、模型、方向与难度，API Key 不落盘。未配置时离线课程照常可用。

## 构建与自测

```text
python build.py --idea "C:/Program Files/JetBrains/IntelliJ IDEA 2026.3.1"
```

无需 Gradle，直接引用目标 IDEA 平台库，输出 JAR、安装 ZIP、源码 ZIP 到 `dist`（可加 `--java-home`）。源码含反编译痕迹。

自测：`src/test/java/cn/projectcoach/RestoredSelfTest.java` 等（生成、清理、去重、定位、报告、原生验收）；`FixtureExport.java` 仅供开发导出夹具。实测结果见 [README-VALIDATION.md](README-VALIDATION.md)，界面安装、真实 AI 与外部基础设施需另行验证。