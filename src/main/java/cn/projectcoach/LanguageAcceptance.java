package cn.projectcoach;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/** Native language commands operate on copies of the current exercise, never reference answers. */
public final class LanguageAcceptance {
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    private LanguageAcceptance() {}

    public static String run(Path exercise, String stack, String source, String id) throws Exception {
        return run(exercise, stack, source, id, null);
    }

    public static String run(Path exercise, String stack, String source, String id, Path projectRoot) throws Exception {
        if (!List.of("C", "Go", "Python", "Vue").contains(stack)) throw new IllegalArgumentException("Unsupported language: " + stack);
        if (!source.matches("[A-Za-z_][A-Za-z0-9_]*\\.[A-Za-z]+")) throw new IllegalArgumentException("Unsafe source filename");
        Path root = exercise.toAbsolutePath().normalize();
        List<Path> context = ancestors(root, projectRoot);
        StringBuilder report = new StringBuilder("## 本题语言验收\n\n方向：" + stack + "\n当前实现：" + root.resolve(source)
                + "\n环境查找范围：" + context + "\n隔离复制当前实现与断言，不读取参考答案。\n");
        Path work = Files.createTempDirectory("coach-language-acceptance-");
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(300);
        try {
            copy(root, source, work.resolve(source));
            switch (stack) {
                case "Python" -> {
                    Path python = python(context);
                    report.append("\nPython：").append(python).append("（优先项目 .venv/venv）\n");
                    copy(root, "acceptance_test.py", work.resolve("acceptance_test.py"));
                    if (id.equals("python-modules")) for (String name : List.of("parser.py", "service.py", "cli.py")) copy(root, name, work.resolve(name));
                    if (!step("1：Python 版本", List.of(python.toString(), "--version"), work, deadline, report)) return report.toString();
                    if (!step("2：unittest 业务与边界断言", List.of(python.toString(), "-c", "import unittest,sys; suite=unittest.defaultTestLoader.loadTestsFromName('acceptance_test'); result=unittest.TextTestRunner(verbosity=2).run(suite); executed=result.testsRun-len(result.skipped); print('EXECUTED_TESTS='+str(executed)); sys.exit(0 if executed>0 and result.wasSuccessful() else 1)"), work, deadline, report)) return report.toString();
                }
                case "C" -> {
                    Path compiler = compiler(context);
                    report.append("\nC 编译器：").append(compiler).append("（项目 CMake 缓存、CC 或 PATH）\n");
                    copy(root, "acceptance.c", work.resolve("acceptance.c"));
                    if (id.equals("c-functions-basic") && Files.exists(root.resolve("parser.h"))) copy(root, "parser.h", work.resolve("parser.h"));
                    List<String> command = new ArrayList<>(List.of(compiler.toString(), "-std=c11", "-Wall", "-Wextra", "-pthread", "acceptance.c"));
                    if (id.equals("c-preprocessor-basic")) {
                        for (String name : List.of("fee.h", "fee.c")) copy(root, name, work.resolve(name));
                        command.add("fee.c");
                    }
                    Path exe = work.resolve(WINDOWS ? "acceptance.exe" : "acceptance");
                    command.addAll(List.of("-o", exe.toString()));
                    if (!step("1：C11 编译当前实现与断言", command, work, deadline, report)) return report.toString();
                    if (!step("2：运行 C 业务与边界断言", List.of(exe.toString()), work, deadline, report)) return report.toString();
                }
                case "Go" -> {
                    Path go = requiredTool("Go", "go");
                    report.append("\nGo：").append(go).append("\n");
                    copy(root, "acceptance_test.go", work.resolve("acceptance_test.go"));
                    if (id.equals("go-packages")) {
                        for (String name : List.of("go.mod", "domain/contact.go", "store/memory.go", "store/acceptance_test.go")) copy(root, name, work.resolve(name));
                        report.append("\n使用本题 go.mod：题目约定 example.com/practice 模块，避免宿主模块名改变题目导入。\n");
                    } else {
                        Path module = first(context, "go.mod");
                        if (module == null) Files.writeString(work.resolve("go.mod"), "module example.com/acceptance\n\ngo 1.22\n");
                        else {
                            copy(module.getParent(), "go.mod", work.resolve("go.mod"));
                            if (Files.isRegularFile(module.resolveSibling("go.sum"))) copy(module.getParent(), "go.sum", work.resolve("go.sum"));
                            report.append("\n模块上下文：").append(module).append("（仅复制模块清单，不执行宿主测试；本地 replace/go.work 未复制时会明确失败）\n");
                        }
                    }
                    if (!step("1：Go 版本", List.of(go.toString(), "version"), work, deadline, report)) return report.toString();
                    if (!step("2：Go race 业务与边界断言", List.of(go.toString(), "test", "-race", "-count=1", "-timeout=45s", id.equals("go-packages") ? "./..." : "."), work, deadline, report)) return report.toString();
                }
                case "Vue" -> {
                    Path node = requiredTool("Node", "node");
                    Path npm = npmCli(node, context);
                    report.append("\nNode：").append(node).append("\nnpm CLI：").append(npm).append("\n依赖使用本题隔离测试清单，不修改或安装到宿主工程；版本实际输出如下。\n");
                    for (String[] pair : List.of(new String[]{"acceptance-package.json", "package.json"}, new String[]{"acceptance-vite.config.js", "vite.config.js"}, new String[]{"Acceptance.spec.js", "Acceptance.spec.js"})) copy(root, pair[0], work.resolve(pair[1]));
                    if (id.equals("vue-engineering")) copy(root, "api.ts", work.resolve("api.ts"));
                    if (id.equals("vue-router")) copy(root, "router.js", work.resolve("router.js"));
                    if (!step("1：Node 版本", List.of(node.toString(), "--version"), work, deadline, report)) return report.toString();
                    if (!step("2：安装隔离测试依赖", List.of(node.toString(), npm.toString(), "install", "--ignore-scripts", "--no-audit", "--no-fund"), work, deadline, report)) return report.toString();
                    if (!step("3：Vitest 业务与组件交互断言", List.of(node.toString(), npm.toString(), "test"), work, deadline, report)) return report.toString();
                }
            }
            report.append("\nPASS：本题当前实现通过现有业务与边界断言；不代表完整生产验收。\n");
        } catch (IOException error) {
            report.append("\nNOT PASSED：环境、当前实现或测试资产未就绪：").append(error.getMessage()).append('\n');
        } finally {
            try (var paths = Files.walk(work)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            } catch (IOException error) {
                report.append("\n临时目录部分文件仍被占用，未修改题目目录：").append(work).append('\n');
            }
        }
        return report.toString();
    }

    static List<Path> ancestors(Path exercise, Path projectRoot) {
        List<Path> paths = new ArrayList<>();
        Path boundary = projectRoot == null ? null : projectRoot.toAbsolutePath().normalize();
        for (Path path = exercise.toAbsolutePath().normalize(); path != null; path = path.getParent()) {
            paths.add(path);
            if (path.equals(boundary)) break;
        }
        return paths;
    }

    static Path python(List<Path> context) throws IOException {
        for (Path path : context) for (String name : List.of(".venv", "venv")) {
            Path candidate = path.resolve(name).resolve(WINDOWS ? "Scripts/python.exe" : "bin/python");
            if (Files.isRegularFile(candidate)) return candidate;
        }
        return requiredTool("Python 3", "python3", "python");
    }

    private static Path compiler(List<Path> context) throws IOException {
        String cc = System.getenv("CC");
        if (cc != null && !cc.isBlank()) return resolveTool("CC", cc);
        for (Path path : context) for (String name : List.of("CMakeCache.txt", "build/CMakeCache.txt", "cmake-build-debug/CMakeCache.txt", "cmake-build-release/CMakeCache.txt")) {
            Path cache = path.resolve(name);
            if (!Files.isRegularFile(cache) || Files.size(cache) > 2_000_000) continue;
            var match = Pattern.compile("(?m)^CMAKE_C_COMPILER:[^=]+=([^\\r\\n]+)").matcher(Files.readString(cache));
            if (match.find()) return resolveTool("CMake C compiler", match.group(1).trim());
        }
        return requiredTool("C11 compiler", "cc", "gcc", "clang");
    }

    static Path npmCli(Path node, List<Path> context) throws IOException {
        List<Path> candidates = new ArrayList<>();
        for (Path path : context) candidates.add(path.resolve("node_modules/npm/bin/npm-cli.js"));
        Path directory = node.getParent();
        candidates.add(directory.resolve("node_modules/npm/bin/npm-cli.js"));
        candidates.add(directory.resolve("../lib/node_modules/npm/bin/npm-cli.js").normalize());
        Path command = NativeAcceptance.findTool("npm");
        if (command != null) {
            candidates.add(command.getParent().resolve("node_modules/npm/bin/npm-cli.js"));
            candidates.add(command.getParent().resolve("../lib/node_modules/npm/bin/npm-cli.js").normalize());
        }
        for (Path candidate : candidates) if (Files.isRegularFile(candidate)) return candidate.toAbsolutePath().normalize();
        throw new IOException("找到 Node 但缺少 npm-cli.js，请安装完整 Node/npm 或在项目安装 npm；Vue 验收不需要 Python。");
    }

    private static Path first(List<Path> context, String name) {
        for (Path path : context) if (Files.isRegularFile(path.resolve(name))) return path.resolve(name);
        return null;
    }
    private static Path resolveTool(String label, String name) throws IOException {
        Path path = NativeAcceptance.findTool(name);
        if (path == null || path.toString().toLowerCase(Locale.ROOT).matches(".*\\.(cmd|bat)$")) throw new IOException("未找到可直接执行的 " + label + "：" + name);
        return path;
    }
    private static Path requiredTool(String label, String... names) throws IOException {
        for (String name : names) {
            Path path = NativeAcceptance.findTool(name);
            if (path != null && !path.toString().toLowerCase(Locale.ROOT).matches(".*\\.(cmd|bat)$")) return path;
        }
        throw new IOException("未找到 " + label + " 可执行文件，请配置项目工具链或 PATH 后重启 IDEA；不会视为测试通过。");
    }
    private static void copy(Path root, String name, Path destination) throws IOException {
        Path source = root.resolve(name).normalize();
        if (!source.startsWith(root) || !Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(source)) throw new IOException("当前实现/测试缺失或为链接：" + source);
        for (Path p = source.getParent(); p != null && p.startsWith(root); p = p.getParent()) if (Files.isSymbolicLink(p)) throw new IOException("拒绝链接目录：" + p);
        Files.createDirectories(destination.getParent());
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }
    private static boolean step(String name, List<String> command, Path work, long deadline, StringBuilder report) throws Exception {
        long left = deadline - System.nanoTime();
        if (left <= 0) { report.append("\nNOT PASSED：总时限300秒已到。\n"); return false; }
        report.append("\n## 阶段 ").append(name).append("\n\n工作目录：").append(work).append("\n命令：\n```text\n").append(String.join(" ", command)).append("\n```\n");
        long started = System.nanoTime();
        TestRunner.Result result = TestRunner.run(command, work, (int)Math.min(300, Math.max(1, TimeUnit.NANOSECONDS.toSeconds(left))));
        report.append("\n|退出码|超时|耗时|\n|---|---|---|\n| ").append(result.exitCode()).append(" | ").append(result.timedOut() ? "是" : "否").append(" | ")
                .append(String.format(Locale.ROOT, "%.2f秒", (System.nanoTime()-started)/1_000_000_000.0)).append(" |\n\n输出（UTF-8，最多64KiB）：\n```text\n")
                .append(result.output().replace("```", "` ` `")).append("\n```\n");
        if (result.exitCode() != 0 || result.timedOut()) { report.append("\nNOT PASSED：当前阶段执行失败或超时，未宣称验收通过。\n"); return false; }
        return true;
    }
}
