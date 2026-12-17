# Project Coach 0.9.11-restored

这是从用户找回的 0.8.0 安装包反编译、修复编译错误后继续开发的恢复版，不是遗失 0.9.10 源码的逐字备份。原安装包未修改。课程与参考实现来自历史包，不使用此前从零草稿替代。

## 安装与使用

- 目标：IntelliJ IDEA 2026.3（263.*），插件运行需 JDK/JBR 25。保留原插件 ID `cn.projectcoach.idea`，作为旧版更新安装。
- 在设置 → 插件 → 齿轮 → 从磁盘安装，选择 `dist/project-coach-0.9.11-restored.zip`，按 IDEA 提示重启。
- 打开本地项目，在右侧 Project Coach 选择方向、章节、知识点及难度。普通与 AI 生成均在项目已配置的源根内创建独立 `project_coach_practice/exercise_<UUID无连字符>`，不覆盖已有练习。Java/Spring 源码及配套断言自动声明与路径对应的包名（包含源根 package prefix）。只有一个源根时直接使用；多模块或多个源根时弹窗选择；没有源根时提示手动选择目录，不自动修改项目结构或源根配置。
- 旧版含连字符的目录不会自动迁移或覆盖，请重新生成练习；如已有作答，先备份再手动合并，勿直接覆盖新文件的包声明。
- 清理会列出有练习的源根，也兼容旧版项目根位置；先选择位置再预览删除，不递归扫描业务目录。
- Java22、C11、Go13、Python14、Spring24、Vue11，共95题。框架、参数/返回值/边界、参考答案与讲解、独立断言资产随题生成。
- Java/Spring 按题目使用不同类名；两个历史 Java 并发题保留 Inventory/RequestCounter。
- 完成当前练习后打开其源码，使用“运行本题独立断言验收”，输入 Python 3.11+ 可执行文件绝对路径；也可在练习目录运行 `python run_acceptance.py`。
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

安装 Python3.11+ 与 IDEA2026.3/JDK25，然后执行：

```text
python build.py --idea "C:/Program Files/JetBrains/IntelliJ IDEA 2026.3.1"
```

可另传 `--java-home`。无需Gradle和额外构建下载；直接使用目标IDEA的公开平台库。输出JAR、安装ZIP和源码ZIP到dist。源码包含反编译痕迹（局部变量命名、unchecked/deprecated提示），不是精确原始源码恢复。

## 自测入口

`src/test/java/cn/projectcoach/RestoredSelfTest.java` 检查95题生成、参数/测试文件、不同Java类名、未知文件阻止删除和清理往返。

`src/test/java/cn/projectcoach/FixtureExport.java` 只用于开发测试，导出参考实现到 `build/fixtures/{id}`；`--starter`导出空实现用于验证拒绝；`--stack Java`等可筛选。**夹具中的参考覆盖仅属于开发测试，不属于用户练习生成或验收逻辑。**

实际验证结果见 `README-VALIDATION.md`。IDEA界面安装/布局、真实AI服务以及未具备的外部基础设施须独立验证，不把编译成功称为全功能验收。
