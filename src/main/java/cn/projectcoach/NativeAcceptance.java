package cn.projectcoach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;

/** Executes only the current implementation and its generated assertions, never reference answers. */
public final class NativeAcceptance {
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    private static final Pattern PACKAGE = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");
    private NativeAcceptance() {}

    public static Path findTool(String... names) {
        String path = System.getenv("PATH");
        for (String name : names) {
            Path direct = Path.of(name);
            if (direct.isAbsolute() && Files.isRegularFile(direct)) return direct.normalize();
            if (path == null) continue;
            for (String directory : path.split(Pattern.quote(java.io.File.pathSeparator))) {
                if (directory.isBlank()) continue;
                directory = directory.replace("\"", "");
                for (String suffix : WINDOWS ? List.of("", ".exe", ".cmd", ".bat") : List.of("")) {
                    Path candidate = Path.of(directory).resolve(name + suffix);
                    if (Files.isRegularFile(candidate) && (WINDOWS || Files.isExecutable(candidate)))
                        return candidate.toAbsolutePath().normalize();
                }
            }
        }
        return null;
    }

    public static String run(Path exercise, String stack, String source, Path jdk) throws Exception {
        return run(exercise, stack, source, jdk, null);
    }

    public static String run(Path exercise, String stack, String source, Path jdk, Integer release) throws Exception {
        if (release != null && release < 7) throw new IllegalArgumentException("不支持的 Java release：" + release);
        if (!List.of("Java", "Spring").contains(stack)) throw new IllegalArgumentException("Native acceptance supports Java/Spring only");
        if (!source.endsWith(".java") || !Path.of(source).getFileName().toString().equals(source))
            throw new IllegalArgumentException("Invalid Java source filename");
        Path java = jdk.resolve("bin").resolve(WINDOWS ? "java.exe" : "java");
        Path javac = jdk.resolve("bin").resolve(WINDOWS ? "javac.exe" : "javac");
        if (!Files.isRegularFile(java) || !Files.isRegularFile(javac)) throw new IOException("JDK requires java and javac: " + jdk);
        StringBuilder report = new StringBuilder("# 本题原生独立断言验收\n\n方向：" + stack + "\n练习目录：" + exercise.toAbsolutePath()
                + "\n当前源码：" + source + "\nJDK：" + jdk + "\n不读取参考答案；只运行当前文件。\n\n");
        Path work = Files.createTempDirectory("coach-native-acceptance-");
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(300);
        try {
            String implementation = current(exercise, source);
            var matcher = PACKAGE.matcher(implementation);
            String pkg = matcher.find() ? matcher.group(1) : "";
            if (stack.equals("Java")) {
                Files.writeString(work.resolve(source), implementation);
                Files.writeString(work.resolve("Acceptance.java"), withPackage(current(exercise, "Acceptance.java"), pkg));
                var compile = new ArrayList<>(List.of(javac.toString(), "-encoding", "UTF-8"));
                if (release != null) compile.addAll(List.of("--release", release.toString()));
                compile.addAll(List.of("-d", ".", source, "Acceptance.java"));
                if (!step("1 · 编译当前实现与验收断言", compile, work, deadline, report)) return report.toString();
                if (!step("2 · 执行业务与边界断言", List.of(java.toString(), "-ea", (pkg.isEmpty() ? "" : pkg + ".") + "Acceptance"), work, deadline, report)) return report.toString();
                report.append("\nJava 验收入口已完整运行；断言数量未独立计数，不将进程数当作测试数量。\n");
            } else {
                Files.writeString(work.resolve("pom.xml"), current(exercise, "acceptance-pom.xml"));
                Path main = work.resolve("src/main/java");
                Path test = work.resolve("src/test/java");
                Files.createDirectories(main);
                Files.createDirectories(test);
                Files.writeString(main.resolve(source), implementation);
                Files.writeString(test.resolve("AcceptanceTest.java"), withPackage(current(exercise, "AcceptanceTest.java"), pkg));
                for (String extra : List.of("NacosAdapter.java", "BatchIO.java", "SocketConfig.java")) {
                    if (Files.exists(exercise.resolve(extra))) Files.writeString(main.resolve(extra), withPackage(current(exercise, extra), pkg));
                }
                Path maker = work.resolve("src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker");
                Files.createDirectories(maker.getParent());
                Files.writeString(maker, "mock-maker-subclass\n");
                Path maven = mavenHome();
                Path launcher;
                try (var files = Files.list(maven.resolve("boot"))) {
                    launcher = files.filter(p -> p.getFileName().toString().matches("plexus-classworlds-.*\\.jar")).findFirst()
                            .orElseThrow(() -> new IOException("Maven launcher missing: " + maven));
                }
                List<String> command = List.of(java.toString(), "-Dmaven.home=" + maven,
                        "-Dmaven.multiModuleProjectDirectory=" + work, "-Dclassworlds.conf=" + maven.resolve("bin/m2.conf"),
                        "-classpath", launcher.toString(), "org.codehaus.plexus.classworlds.launcher.Launcher", "-B", "-q", "test");
                boolean succeeded = step("1 · Maven 编译与 JUnit 验收", command, work, deadline, report);
                int executed = executedTests(work.resolve("target/surefire-reports"), report);
                if (!succeeded) return report.toString();
                if (executed == 0) {
                    report.append("\nNOT PASSED：未找到实际执行且未跳过的 JUnit 测试。\n");
                    return report.toString();
                }
                report.append("\nJUnit 实际执行：").append(executed).append(" 项。\n");
            }
            report.append("\nPASS：本题当前实现通过现有业务与边界断言；不代表完整生产验收。\n");
        } catch (IOException error) {
            report.append("\nNOT PASSED：").append(error.getMessage()).append('\n');
        } finally {
            try (var files = Files.walk(work)) {
                for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            } catch (IOException cleanup) {
                report.append("\n临时目录清理未完成：").append(work).append("（").append(cleanup.getMessage()).append("）\n");
            }
        }
        return report.toString();
    }

    private static boolean step(String stage, List<String> command, Path work, long deadline, StringBuilder report) throws Exception {
        long left = deadline - System.nanoTime();
        if (left <= 0) {
            report.append("\nNOT PASSED：验收总时限 300 秒已到。\n");
            return false;
        }
        report.append("\n### 阶段 ").append(stage).append("\n\n命令：\n```text\n").append(String.join(" ", command)).append("\n```\n");
        long started = System.nanoTime();
        TestRunner.Result result = TestRunner.run(command, work, (int)Math.min(300, Math.max(1, TimeUnit.NANOSECONDS.toSeconds(left))));
        report.append("\n| 退出码 | 超时 | 耗时 |\n| --- | --- | --- |\n| ").append(result.exitCode())
                .append(" | ").append(result.timedOut() ? "是" : "否").append(" | ")
                .append(String.format(Locale.ROOT, "%.2f 秒", (System.nanoTime() - started) / 1_000_000_000.0)).append(" |\n")
                .append("\n输出（UTF-8，最多64KiB；截断时请查看原构建日志）：\n```text\n")
                .append(result.output().replace("```", "` ` `")).append("\n```\n");
        if (result.timedOut() || result.exitCode() != 0) {
            report.append("\nNOT PASSED：编译、测试失败或执行超时。\n");
            return false;
        }
        return true;
    }

    private static String current(Path exercise, String name) throws IOException {
        Path file = exercise.resolve(name);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) throw new IOException("当前实现或测试文件缺失/为链接：" + file);
        return Files.readString(file);
    }

    private static String withPackage(String text, String pkg) {
        String declaration = pkg.isEmpty() ? "" : "package " + pkg + ";\n";
        return PACKAGE.matcher(text).find() ? PACKAGE.matcher(text).replaceFirst(java.util.regex.Matcher.quoteReplacement(declaration)) : declaration + text;
    }

    private static Path mavenHome() throws IOException {
        var candidates = new ArrayList<Path>();
        for (String variable : List.of("MAVEN_HOME", "M2_HOME")) {
            String value = System.getenv(variable);
            if (value != null && !value.isBlank()) candidates.add(Path.of(value));
        }
        Path executable = findTool("mvn");
        if (executable != null && executable.getParent() != null) candidates.add(executable.getParent().getParent());
        String ideaHome = System.getProperty("idea.home.path");
        if (ideaHome != null) {
            candidates.add(Path.of(ideaHome, "plugins/maven-plugin/lib/maven3"));
            candidates.add(Path.of(ideaHome, "plugins/maven/lib/maven3"));
        }
        for (Path path : candidates) if (Files.isDirectory(path.resolve("boot")) && Files.isRegularFile(path.resolve("bin/m2.conf"))) return path.toAbsolutePath().normalize();
        throw new IOException("未找到 Maven。请配置 Maven 到 PATH/MAVEN_HOME，或启用 IDEA 内置 Maven 插件；无需 Python。");
    }

    private static int executedTests(Path directory, StringBuilder report) throws Exception {
        if (!Files.isDirectory(directory)) return 0;
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        int total = 0;
        int failed = 0;
        report.append("\n### JUnit 用例明细\n\n| 测试类 | 用例 | 结果 |\n| --- | --- | --- |\n");
        try (var paths = Files.list(directory)) {
            for (Path path : paths.filter(p -> p.getFileName().toString().matches("TEST-.*\\.xml")).toList()) {
                var suite = factory.newDocumentBuilder().parse(path.toFile()).getDocumentElement();
                int failures = Integer.parseInt(suite.getAttribute("failures"));
                int errors = Integer.parseInt(suite.getAttribute("errors"));
                failed += failures + errors;
                total += Integer.parseInt(suite.getAttribute("tests")) - Integer.parseInt(suite.getAttribute("skipped"));
                var cases = suite.getElementsByTagName("testcase");
                for (int i = 0; i < cases.getLength(); i++) {
                    var item = (org.w3c.dom.Element) cases.item(i);
                    String status = item.getElementsByTagName("skipped").getLength() > 0 ? "跳过"
                            : item.getElementsByTagName("failure").getLength() + item.getElementsByTagName("error").getLength() > 0 ? "失败" : "通过";
                    report.append("| ").append(cell(item.getAttribute("classname"))).append(" | ")
                            .append(cell(item.getAttribute("name"))).append(" | ").append(status).append(" |\n");
                }
            }
        }
        if (failed != 0) throw new IOException("JUnit 报告包含 " + failed + " 个失败或错误，请查看上方用例与日志。");
        return total;
    }

    private static String cell(String text) {
        return text.replace("|", "\\|").replace("\r", " ").replace("\n", " ");
    }
}
