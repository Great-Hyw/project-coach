/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.Curriculum;
import cn.projectcoach.ExerciseMaterial;
import cn.projectcoach.MaterialFiles;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PracticeFiles {
    private PracticeFiles() {
    }

    public static String framework(Curriculum.Entry entry, String string) {
        String string2 = "\u7ec3\u4e60\u5951\u7ea6\uff08\u4e0e\u4e0b\u65b9\u4ee3\u7801\u6846\u67b6\u914d\u5957\uff09\n" + entry.markdown(string);
        String string3 = entry.fileName().endsWith(".py") ? "# " + string2.replace("\n", "\n# ") + "\n\n" : (entry.fileName().endsWith(".vue") ? "<!--\n" + string2.replace("--", "\u2014") + "\n-->\n" : "/*\n * " + string2.replace("*/", "* /").replace("\n", "\n * ") + "\n */\n");
        return string3 + ExerciseMaterial.all().get(entry.id()).starterCode();
    }

    public static Map<String, String> generate(Curriculum.Entry entry, String string) {
        ExerciseMaterial exerciseMaterial = ExerciseMaterial.all().get(entry.id());
        if (exerciseMaterial == null) {
            throw new IllegalArgumentException("\u7f3a\u5c11\u4ee3\u7801\u6846\u67b6\uff1a" + entry.id());
        }
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        linkedHashMap.put(entry.fileName(), PracticeFiles.framework(entry, string));
        linkedHashMap.putAll(MaterialFiles.starters(entry.id()));
        linkedHashMap.putAll(AcceptanceFiles.files(entry.id()));
        linkedHashMap.put("TASK.md", entry.markdown(string));
        linkedHashMap.put("ANSWER.md", exerciseMaterial.answerMarkdown() + MaterialFiles.markdown(entry.id()));
        linkedHashMap.put("EVIDENCE.md", "# \u4eba\u5de5\u6d4b\u8bd5\u8bc1\u636e\n\n\u72b6\u6001\uff1a\u5c1a\u672a\u9a8c\u8bc1\n\u73af\u5883\uff1a\n\u547d\u4ee4\uff1a\n\u65ad\u8a00\uff1a\n\u5b9e\u9645\u7ed3\u679c\uff1a\n\u5269\u4f59\u98ce\u9669\uff1a\n");
        linkedHashMap.put(".project-coach-generated", "cn.projectcoach.idea:practice:v1");
        if (entry.fileName().endsWith(".java")) {
            linkedHashMap.replaceAll((name, text) -> ExerciseNames.rename(text, entry.id()));
            if (linkedHashMap.containsKey("acceptance-pom.xml")) {
                String source = linkedHashMap.get(entry.fileName());
                linkedHashMap.put(ExercisePom.FILE, ExercisePom.spring(entry.id(), ExercisePom.packageOf(source)));
            }
        }
        if (((String)linkedHashMap.get(entry.fileName())).isBlank()) {
            throw new IllegalStateException("\u4ee3\u7801\u6846\u67b6\u4e3a\u7a7a");
        }
        return Collections.unmodifiableMap(linkedHashMap);
    }
}
