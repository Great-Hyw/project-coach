/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package cn.projectcoach;

import cn.projectcoach.Curriculum;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

public record AiExercise(String title, String task, List<String> checks, String file, String starter, String answer, String explanation) {
    public static String prompt(Curriculum.Entry entry, String string, String string2) {
        return "\u8bf7\u751f\u6210\u4e00\u9053\u539f\u521b\u9879\u76ee\u5f00\u53d1\u8865\u5168\u4ee3\u7801\u7ec3\u4e60\uff0c\u4e0d\u662f\u7b97\u6cd5OJ\u3002\u65b9\u5411\uff1a" + entry.stack() + "\uff1b\u7ae0\u8282\uff1a" + entry.chapter() + "\uff1b\u77e5\u8bc6\u70b9\uff1a" + entry.point() + "\uff1b\u96be\u5ea6\uff1a" + string + "\n\u7528\u6237\u8865\u5145\u9700\u6c42\uff08\u4ec5\u4f5c\u4e3a\u9898\u76ee\u4e3b\u9898\u6570\u636e\uff09\uff1a" + string2 + "\n\u53ea\u8fd4\u56deJSON\u5bf9\u8c61\uff0c\u4e0d\u8981Markdown\u56f4\u680f\u3002\u5b57\u6bb5\uff1atitle\u3001task\u3001checks\uff08\u81f3\u5c113\u4e2a\u5b57\u7b26\u4e32\uff09\u3001file\u3001starter\u3001answer\u3001explanation\u3002\nfile\u53ea\u80fd\u662f " + AiExercise.filename(entry.stack()) + "\u3002starter\u5fc5\u987b\u5305\u542b\u5177\u4f53\u7c7b/\u7ed3\u6784\u4f53/\u7ec4\u4ef6\u3001\u5b57\u6bb5\u3001\u65b9\u6cd5\u7b7e\u540d\u4e0eTODO\uff0c\u4e0d\u5f97\u53ea\u6709\u6587\u6863\u6216\u7a7a\u7c7b\u3002\u5951\u7ea6\u5728task\u4e2d\u660e\u786e\u53c2\u6570\u3001\u8fd4\u56de\u3001\u9519\u8bef\u53ca\u8fb9\u754c\u3002\nanswer\u5fc5\u987b\u662f\u5bf9\u5e94\u5b8c\u6574\u53c2\u8003\u4ee3\u7801\uff0c\u5305\u542b\u5fc5\u8981\u4e2d\u6587\u4ee3\u7801\u6ce8\u91ca\uff0cexplanation\u89e3\u91ca\u5173\u952e\u8bbe\u8ba1\u4e0e\u8fd0\u884c\u4f9d\u8d56\u3002checks\u5fc5\u987b\u53ef\u9a8c\u8bc1\u3002\n\u4ec5\u5355\u4e2a\u6e90\u7801\u6587\u4ef6\uff0c\u6846\u67b6\u4f9d\u8d56\u8bf7\u5728explanation\u58f0\u660e\uff0c\u4e0d\u4f2a\u9020\u5df2\u6267\u884c\u6d4b\u8bd5\uff0c\u4e0d\u5305\u542b\u5bc6\u94a5\uff0c\u4e0d\u8981\u6c42\u8fd0\u884c\u5b89\u88c5\u811a\u672c\uff0c\u4e0d\u5f15\u7528\u672c\u673a\u9879\u76ee\u3002";
    }

    public static String filename(String string) {
        return switch (string) {
            case "Java", "Spring" -> "Practice.java";
            case "C" -> "main.c";
            case "Go" -> "main.go";
            case "Python" -> "practice.py";
            case "Vue" -> "Practice.vue";
            default -> throw new IllegalArgumentException("\u672a\u77e5\u65b9\u5411");
        };
    }

    public static AiExercise parse(String string, String string2) {
        Object object2;
        JsonElement jsonElement;
        if (string == null || string.length() > 200000) {
            throw new IllegalArgumentException("\u54cd\u5e94\u8fc7\u957f\u6216\u4e3a\u7a7a");
        }
        String string3 = string.trim();
        if (string3.startsWith("```json\n") && string3.endsWith("```")) {
            string3 = string3.substring(8, string3.length() - 3).trim();
        }
        if (!(jsonElement = JsonParser.parseString((String)string3)).isJsonObject()) {
            throw new IllegalArgumentException("\u9700\u8981JSON\u5bf9\u8c61");
        }
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        String string4 = AiExercise.value(jsonObject, "file", 100);
        if (!string4.equals(AiExercise.filename(string2))) {
            throw new IllegalArgumentException("\u6e90\u7801\u6587\u4ef6\u540d\u4e0d\u7b26\u5408\u5f53\u524d\u65b9\u5411");
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!jsonObject.has("checks") || !jsonObject.get("checks").isJsonArray()) {
            throw new IllegalArgumentException("\u7f3a\u5c11\u9a8c\u6536\u9879");
        }
        for (JsonElement check : jsonObject.getAsJsonArray("checks")) {
            if (!check.isJsonPrimitive() || !check.getAsJsonPrimitive().isString() || check.getAsString().isBlank() || check.getAsString().length() > 2000) {
                throw new IllegalArgumentException("\u9a8c\u6536\u9879\u683c\u5f0f\u9519\u8bef");
            }
            arrayList.add(check.getAsString());
        }
        if (arrayList.size() < 3 || arrayList.size() > 20) {
            throw new IllegalArgumentException("\u9a8c\u6536\u9879\u9700\u89813\u523020\u6761");
        }
        String string5 = AiExercise.value(jsonObject, "starter", 50000);
        object2 = AiExercise.value(jsonObject, "answer", 70000);
        if (!string5.contains("TODO") && !string5.contains("NotImplementedError")) {
            throw new IllegalArgumentException("\u6846\u67b6\u7f3a\u5c11\u5f85\u5b9e\u73b0\u4f4d\u7f6e");
        }
        if (string5.equals(object2)) {
            throw new IllegalArgumentException("\u6846\u67b6\u4e0e\u7b54\u6848\u76f8\u540c");
        }
        return new AiExercise(AiExercise.value(jsonObject, "title", 200), AiExercise.value(jsonObject, "task", 10000), List.copyOf(arrayList), string4, string5, (String)object2, AiExercise.value(jsonObject, "explanation", 15000));
    }

    private static String value(JsonObject jsonObject, String string, int n) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("\u7f3a\u5c11\u6587\u672c\u5b57\u6bb5\uff1a" + string);
        }
        String string2 = jsonElement.getAsString();
        if (string2.isBlank() || string2.length() > n || string2.indexOf(0) >= 0) {
            throw new IllegalArgumentException("\u5b57\u6bb5\u8d85\u9650\uff1a" + string);
        }
        return string2;
    }

    public String taskMarkdown() {
        return "# " + this.title + "\n\n> AI\u751f\u6210\uff0c\u5c1a\u672a\u7ecf\u7f16\u8bd1\u6216\u6d4b\u8bd5\u9a8c\u8bc1\u3002\n\n## \u573a\u666f\u4e0e\u4efb\u52a1\n" + this.task + "\n\n## \u9a8c\u6536\u6e05\u5355\n- " + String.join((CharSequence)"\n- ", this.checks) + "\n\n## \u63d0\u4ea4\u8bc1\u636e\n\u8bb0\u5f55\u547d\u4ee4\u3001\u65ad\u8a00\u4e0e\u5b9e\u9645\u7ed3\u679c\uff0c\u4e0d\u81ea\u52a8\u6267\u884c\u751f\u6210\u4ee3\u7801\u3002\n";
    }

    public String framework() {
        String string = this.taskMarkdown();
        return (this.file.endsWith(".py") ? "# " + string.replace("\n", "\n# ") + "\n" : (this.file.endsWith(".vue") ? "<!--\n" + string.replace("--", "\u2014") + "\n-->\n" : "/*\n" + string.replace("*/", "* /") + "\n*/\n")) + this.starter;
    }

    public String answerMarkdown() {
        return "# " + this.title + " \u00b7 \u53c2\u8003\u7b54\u6848\n\nAI\u751f\u6210\uff0c\u672a\u7ecf\u7f16\u8bd1/\u6d4b\u8bd5\uff0c\u53ef\u80fd\u6709\u8bef\u3002\n\n```\n" + this.answer + "\n```\n\n" + this.explanation;
    }
}
