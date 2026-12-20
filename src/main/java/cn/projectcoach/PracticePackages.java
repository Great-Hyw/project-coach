package cn.projectcoach;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.lang.model.SourceVersion;

final class PracticePackages {
    static final String ROOT = "project_coach_practice";
    private PracticePackages() {}

    static String directory() { return "exercise_" + UUID.randomUUID().toString().replace("-", ""); }

    static String packageName(String prefix, String directory) {
        String name = (prefix.isEmpty() ? "" : prefix + ".") + ROOT + "." + directory;
        if (!SourceVersion.isName(name)) throw new IllegalArgumentException("非法 Java 包名：" + name);
        return name;
    }

    static String source(String text, String name) {
        String declaration = "package " + name + ";";
        if (java.util.regex.Pattern.compile("(?m)^\\s*package\\s+[\\w.]+\\s*;").matcher(text).find()) {
            return text.replaceFirst("(?m)^\\s*package\\s+[\\w.]+\\s*;", declaration);
        }
        return declaration + "\n\n" + text;
    }

    static Map<String, String> files(Map<String, String> files, String name) {
        Map<String, String> result = new LinkedHashMap<>(files);
        result.replaceAll((file, text) -> {
            if (file.endsWith(".java")) return source(text, name);
            if (file.equals("pom.xml")) return text.replace("<groupId>cn.practice</groupId>", "<groupId>" + name + "</groupId>");
            if (file.equals("ANSWER.md")) return text.replace("package cn.practice;", "package " + name + ";")
                    .replaceAll("```java\\s*\\n(?!package )", "```java\npackage " + name + ";\n\n");
            return text;
        });
        return result;
    }
}
