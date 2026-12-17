/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class EnvironmentDetector {
    private EnvironmentDetector() {
    }

    public static List<Detection> detect(Path path2) {
        return EnvironmentDetector.detect(System.getenv(), path -> Files.isRegularFile(path, new LinkOption[0]), EnvironmentDetector.read(path2, "package.json"), EnvironmentDetector.read(path2, "pom.xml") + EnvironmentDetector.read(path2, "build.gradle") + EnvironmentDetector.read(path2, "build.gradle.kts"));
    }

    static List<Detection> detect(Map<String, String> map, Predicate<Path> predicate, String string, String string2) {
        boolean bl = EnvironmentDetector.home(map, "JAVA_HOME", "javac", predicate) || EnvironmentDetector.tool(map, "javac", predicate);
        boolean bl2 = true;
        boolean bl3 = EnvironmentDetector.home(map, "GOROOT", "go", predicate) || EnvironmentDetector.tool(map, "go", predicate);
        boolean bl4 = EnvironmentDetector.tool(map, "python", predicate) || EnvironmentDetector.tool(map, "python3", predicate) || EnvironmentDetector.home(map, "VIRTUAL_ENV", "python", predicate);
        boolean bl5 = true;
        boolean bl6 = bl;
        return List.of(new Detection("Java", bl, "JAVA_HOME/bin/javac \u6216 PATH \u4e2d\u7684 javac"), new Detection("C", bl2, "\u9ed8\u8ba4\u663e\u793a\u77e5\u8bc6\u4f53\u7cfb\uff1b\u8fd0\u884c C \u4ee3\u7801\u4ecd\u9700\u81ea\u884c\u5b89\u88c5\u7f16\u8bd1\u5668"), new Detection("Go", bl3, "GOROOT/bin/go \u6216 PATH \u4e2d\u7684 go"), new Detection("Python", bl4, "PATH \u4e2d\u7684 python/python3 \u6216 VIRTUAL_ENV/bin/python"), new Detection("Spring", bl6, "\u68c0\u6d4b\u5230 Java \u5373\u663e\u793a Spring\uff0c\u65e0\u9700\u9879\u76ee\u4f9d\u8d56\u58f0\u660e"), new Detection("Vue", bl5, "\u9ed8\u8ba4\u663e\u793a\u77e5\u8bc6\u4f53\u7cfb\uff1b\u8fd0\u884c Vue \u9879\u76ee\u4ecd\u9700 Node.js \u4e0e\u9879\u76ee\u4f9d\u8d56"));
    }

    private static String value(Map<String, String> map, String string) {
        return map.entrySet().stream().filter(entry -> ((String)entry.getKey()).equalsIgnoreCase(string)).map(Map.Entry::getValue).findFirst().orElse("");
    }

    private static boolean home(Map<String, String> map, String string, String string2, Predicate<Path> predicate) {
        String string3 = EnvironmentDetector.value(map, string);
        if (string3.isBlank()) {
            return false;
        }
        return EnvironmentDetector.candidate(string3 + "/bin", string2, predicate) || EnvironmentDetector.candidate(string3 + "/Scripts", string2, predicate);
    }

    private static boolean tool(Map<String, String> map, String string, Predicate<Path> predicate) {
        for (String string2 : EnvironmentDetector.value(map, "PATH").split(Pattern.quote(File.pathSeparator))) {
            if (string2.isBlank() || !EnvironmentDetector.candidate(string2.replace("\"", ""), string, predicate)) continue;
            return true;
        }
        return false;
    }

    private static boolean candidate(String string, String string2, Predicate<Path> predicate) {
        for (String string3 : new String[]{"", ".exe"}) {
            try {
                if (!predicate.test(Path.of(string, string2 + string3))) continue;
                return true;
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
        return false;
    }

    private static String read(Path path, String string) {
        if (path == null) {
            return "";
        }
        try {
            Path path2 = path.resolve(string);
            if (Files.size(path2) > 0x100000L) {
                return "";
            }
            return Files.readString(path2);
        }
        catch (Exception exception) {
            return "";
        }
    }

    public record Detection(String stack, boolean available, String evidence) {
    }
}

