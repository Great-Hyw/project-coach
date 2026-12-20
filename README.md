# Project Coach 0.9.15-restored

这是从用户找回的 0.8.0 安装包反编译、修复编译错误后继续开发的恢复版，不是遗失 0.9.10 源码的逐字备份。原安装包未修改。课程与参考实现来自历史包，不使用此前从零草稿替代。

最新安装包：[Release v0.9.15-restored](https://github.com/Great-Hyw/project-coach/releases/tag/v0.9.15-restored)（历史版本见 [Releases](https://github.com/Great-Hyw/project-coach/releases)）。

## 安装与使用

- 兼容范围：`<idea-version since-build="263"/>`，不设上限，2026.3 及以后各版本（含 2026.3.2 补丁版和后续大版本）都能直接安装，不必等插件重新打包。字节码按 Java 21 目标编译，可在 JBR 21 及以上运行。保留原插件 ID `cn.projectcoach.idea`，作为旧版更新安装。
- 打开文件的实现已改用 2026.3 起的新入口 `FileEditorManager.requestOpenFile`（带焦点请求），不再依赖已弃用的同步 `openFile`；包名前缀改为由源根相对路径推导，不再调用已弃用的 `ProjectFileIndex.getPackageNameByDirectory`。
- 在设置 → 插件 → 齿轮 → 从磁盘安装，选择 `dist/project-coach-0.9.15-restored.zip`，按 IDEA 提示重启。
- 打开本地项目，在右侧 Project Coach 选择方向、章节、知识点及难度。普通与 AI 生成均在项目已配置的源根内创建独立 `project_coach_practice/exercise_<UUID无连字符>`，不覆盖已有练习。同项目内再次生成相同内置题目时跨源根查找并打开原练习，不新增副本；旧题兼容 TASK 中的题目 ID，AI 题对完全相同内容去重。Java/Spring 源码及配套断言自动声明与路径对应的包名（包含源根 package prefix）。只有一个源根时直接使用；多模块或多个源根时弹窗选择；没有源根时提示手动选择目录，不自动修改项目结构或源根配置。
- 旧版含连字符的目录不会自动迁移或覆盖，请重新生成练习；如已有作答，先备份再手动合并，勿直接覆盖新文件的包声明。
- 清理会列出有练习的源根，也兼容旧版项目根位置；先选择位置再预览删除，不递归扫描业务目录。删除最后一个练习后，若生成的 `project_coach_practice`（旧版为 `project-coach-practice`）已空，会一并删除该空容器目录；容器里还有别的练习或用户文件时保留。
- Java22、C11、Go13、Python14、Spring24、Vue11，共95题。框架、参数/返回值/边界、参考答案与讲解、独立断言资产随题生成。参考答案的代码块只放可直接运行的实现，实现要点与边界放在下方单独的「实现解释与边界」一节，不再以注释形式重复塞进方法体。
- Java/Spring 按题目使用不同类名；两个历史 Java 并发题保留 Inventory/RequestCounter。
- Spring 题会在练习目录一并生成 `pom.xml`，坐标与验收依赖一致（spring-boot-starter-parent 3.3.5、各 starter、mybatis/kafka/nacos、测试依赖），生成时会自动把该 `pom.xml` 登记为 Maven 工程并触发导入，`org.springframework.*` 等导入随依赖解析变正常（Maven 插件被禁用时退回手动：右键 `pom.xml` → 添加为 Maven 项目）；练习目录自身就是一个可执行 `mvn test` 的模块，源码按主代码、`AcceptanceTest.java` 只按测试代码编译。
- 完成当前练习后打开其源码，点击“运行本题独立断言验收”。自动定位所属题目并识别附近项目构建配置，源码语言与题目元数据不符时停止。Java 使用模块/项目 JDK，Spring 使用 JDK 与 Maven/JUnit，C 使用 C 编译器，Go 使用 go test，Vue 使用 Node/npm/Vitest；只有 Python 题使用 Python，不需要手填路径。各题仍使用隔离的随题断言，不运行整个宿主项目的测试。也可在练习目录手动运行备用 `python run_acceptance.py`。
- 结果统一保存在本题目录 `ACCEPTANCE-REPORT.md`，标题直接给出 ✅ 通过或 ❌ 未通过，正文先列结论与验收方式，执行日志折叠在明细区；再次验收更新同一文件，不创建散落的临时报告。该报告包含在练习安全清理白名单中，也可在验收按钮右键清除本题报告。
- 程序只测试当前实现，不从 `ANSWER.md` 提取代码。所有生成测试最初均为“尚未执行”，缺依赖、编译失败和断言失败都不算通过。静态审查仅提供线索，不代替运行测试。

## 验收依赖与边界

- Java：JDK21+；Spring：JDK21+、Maven、首次下载依赖的网络；C：C11编译器（CC可指定）、pthread；Go：Go1.22+与支持 race 的本机C工具链；Python：3.11+；Vue：Node20.19+、npm与首次下载依赖的网络。
- JAVA_HOME 可指定验收用JDK；CC可指定C编译器。IDEA启动后才新增的环境变量通常需重启IDEA。
- 测试复制当前实现至临时构建目录，不修改宿主 Maven/npm 工程。Spring/Vue首次可能联网下载测试依赖。
- Spring测试使用隔离对象、MockMvc、测试依赖；不证明真实 Kafka/Nacos/Redis/PostgreSQL 部署、消息恢复或端到端 exactly-once。具体题目仍需补生产基础设施集成证据。
- 本地执行不是安全沙箱，拥有当前用户权限，可能读写文件/联网/创建进程。仅运行你信任的代码。按钮执行有明确确认、300秒超时及64KiB报告上限。
- 安全清理先预览、再确认，拒绝未知文件和链接，发现未保存编辑时停止；会删除已选择目录中你的修改与测试记录，务必先备份。

## AI与记忆

保留可选AI出题与AI评审。每次发送前可预览发送内容；AI出题不读取项目代码，AI评审仅发送当前文件和题目，均不自动执行返回代码。仅记住 HTTPS endpoint、模型、方向、难度；API Key仅请求内使用，不持久化。不要将密钥放进地址路径。未配置或不使用AI时，离线课程仍可用。AI功能真实联网请求须用户自备服务与凭证，构建测试不调用付费API。

## 从源码构建

安装 Python3.11+ 与 IDEA 2026.3+（自带 JBR21+），然后执行：

```text
python build.py --idea "C:/Program Files/JetBrains/IntelliJ IDEA 2026.3.1"
```

可另传 `--java-home`。无需Gradle和额外构建下载；直接使用目标IDEA的公开平台库。输出JAR、安装ZIP和源码ZIP到dist。编译目标为 Java 21 字节码；源码包含反编译痕迹（局部变量命名、unchecked 提示），不是精确原始源码恢复。

## 自测入口

`src/test/java/cn/projectcoach/RestoredSelfTest.java` 检查95题生成、参数/测试文件、不同Java类名、未知文件阻止删除和清理往返。

`src/test/java/cn/projectcoach/FixtureExport.java` 只用于开发测试，导出参考实现到 `build/fixtures/{id}`；`--starter`导出空实现用于验证拒绝；`--stack Java`等可筛选。**夹具中的参考覆盖仅属于开发测试，不属于用户练习生成或验收逻辑。**

实际验证结果见 `README-VALIDATION.md`。IDEA界面安装/布局、真实AI服务以及未具备的外部基础设施须独立验证，不把编译成功称为全功能验收。
