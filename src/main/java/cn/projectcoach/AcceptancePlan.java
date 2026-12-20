package cn.projectcoach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Project discovery does not execute build scripts or run unrelated project tests. */
final class AcceptancePlan {
    record Plan(String stack, Path projectRoot, Path configuration, String method) {}
    private AcceptancePlan() {}

    static Integer javaRelease(Plan plan) throws IOException {
        if (plan.configuration() == null) return null;
        String xml = Files.readString(plan.configuration());
        if (!plan.configuration().getFileName().toString().equals("pom.xml")) {
            for (String expression : List.of("(?:sourceCompatibility|targetCompatibility)\\s*=\\s*['\"](?:1\\.)?(\\d+)['\"]", "JavaLanguageVersion\\.of\\(\\s*(\\d+)\\s*\\)", "JavaVersion\\.VERSION_(?:1_)?(\\d+)")) {
                var match = java.util.regex.Pattern.compile(expression).matcher(xml);
                if (match.find()) return Integer.valueOf(match.group(1));
            }
            return null;
        }
        for (String property : List.of("maven.compiler.release", "maven.compiler.target", "java.version")) {
            var match = java.util.regex.Pattern.compile("<" + java.util.regex.Pattern.quote(property) + ">\\s*(?:1\\.)?(\\d+)\\s*</" + java.util.regex.Pattern.quote(property) + ">").matcher(xml);
            if (match.find()) return Integer.valueOf(match.group(1));
        }
        return null;
    }

    static Plan discover(AcceptanceTarget.Target target, Path boundary) throws IOException {
        String source = target.source();
        String language = source.endsWith(".java") ? "Java" : source.endsWith(".c") ? "C"
                : source.endsWith(".go") ? "Go" : source.endsWith(".py") ? "Python" : source.endsWith(".vue") ? "Vue" : "";
        String declared = target.stack().equals("Spring") ? "Java" : target.stack();
        if (!language.equals(declared)) throw new IOException("源码语言与题目验收资产不匹配：" + source + " / " + target.stack() + "。已停止，避免运行错误验收。");
        List<String> configs = switch (language) {
            case "Java" -> List.of("pom.xml", "build.gradle.kts", "build.gradle");
            case "C" -> List.of("CMakeLists.txt", "meson.build", "Makefile", "compile_commands.json");
            case "Go" -> List.of("go.mod", "go.work");
            case "Python" -> List.of("pyproject.toml", "pytest.ini", "requirements.txt");
            case "Vue" -> List.of("package.json");
            default -> throw new IOException("无法识别当前源码语言：" + source);
        };
        Path config = null;
        Path limit = boundary == null ? null : boundary.toAbsolutePath().normalize();
        Path dir = target.directory().toAbsolutePath().normalize();
        for (; dir != null; dir = dir.getParent()) {
            for (String name : configs) if (Files.isRegularFile(dir.resolve(name))) { config = dir.resolve(name); break; }
            if (config != null || dir.equals(limit)) break;
        }
        Path root = config == null ? (limit == null ? target.directory() : limit) : config.getParent();
        String method = switch (language) {
            case "Java" -> target.stack().equals("Spring") ? "JDK + Maven / JUnit（本题隔离测试工程）" : "JDK javac + java -ea（本题独立断言）";
            case "C" -> "C 编译器 + 本题 C 断言程序";
            case "Go" -> "go test -race（本题测试包）";
            case "Python" -> "项目 Python / unittest";
            case "Vue" -> "Node + npm / Vitest（本题组件测试）";
            default -> throw new IOException("无法选择验收方式");
        };
        return new Plan(target.stack(), root, config, method);
    }
}
