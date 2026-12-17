/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.CMaterials;
import cn.projectcoach.GoMaterials;
import cn.projectcoach.JavaMaterials;
import cn.projectcoach.PythonMaterials;
import cn.projectcoach.SpringMaterials;
import cn.projectcoach.VueMaterials;
import java.util.LinkedHashMap;
import java.util.Map;

public record ExerciseMaterial(String fileName, String solution, String explanation) {
    public static final String START = "/*<implement>*/";
    public static final String END = "/*</implement>*/";

    public ExerciseMaterial {
        if (!solution.contains(START) || !solution.contains(END) || explanation.isBlank()) {
            throw new IllegalArgumentException("Material needs an implementation and explanation");
        }
        int n = 0;
        while ((n = solution.indexOf(START, n)) >= 0) {
            int n2 = solution.indexOf(END, n + START.length());
            if (n2 < 0 || solution.substring(n + START.length(), n2).contains(START)) {
                throw new IllegalArgumentException("Unbalanced implementation markers");
            }
            n = n2 + END.length();
        }
    }

    public String answerCode() {
        String string;
        int n;
        String string2 = this.explanation.replace("*/", "* /").replace("\r", "");
        if (this.fileName.endsWith(".py")) {
            n = this.solution.indexOf(START);
            int n2 = this.solution.lastIndexOf(10, n) + 1;
            String string3 = this.solution.substring(n2, n);
            String string4 = string3.substring(0, string3.indexOf(35));
            string = "\u5b9e\u73b0\u8981\u70b9\uff1a" + string2.replace("\n", "\n" + string4 + "# ");
        } else {
            string = "/* \u5b9e\u73b0\u8981\u70b9\uff1a\n * " + string2.replace("\n", "\n * ") + "\n */";
        }
        n = this.solution.indexOf(START);
        return (this.solution.substring(0, n) + string + this.solution.substring(n + START.length())).replace(START, "").replace(END, "");
    }

    public String starterCode() {
        int n;
        String object = this.solution;
        while ((n = ((String)object).indexOf(START)) >= 0) {
            int n2 = ((String)object).indexOf(END, n);
            Object object2 = this.fileName.endsWith(".java") ? "\n        // TODO \u5b8c\u6210\u6b64\u65b9\u6cd5\uff0c\u53c2\u8003 TASK.md \u7684\u5951\u7ea6\u4e0e\u9a8c\u6536\u9879\n        throw new UnsupportedOperationException(\"\u5f85\u5b9e\u73b0\");\n    " : (this.fileName.endsWith(".py") ? "\n                raise NotImplementedError(\"\u5f85\u5b9e\u73b0\uff1a\u89c1 TASK.md \u5951\u7ea6\")\n                # " : (this.fileName.endsWith(".go") ? "\n    // TODO \u5b9e\u73b0\u5951\u7ea6\n    panic(\"\u5f85\u5b9e\u73b0\")\n" : (this.fileName.endsWith(".c") ? "\n    /* TODO \u6309\u5951\u7ea6\u5b9e\u73b0\uff1babort\u9632\u6b62\u672a\u5b9e\u73b0\u65f6\u5047\u88c5\u6210\u529f */\n    abort();\n" : "\n// TODO \u5f85\u5b9e\u73b0\nthrow new Error('\u5f85\u5b9e\u73b0\uff1a\u89c1 TASK.md')\n")));
            if (this.fileName.endsWith(".py")) {
                int n3 = ((String)object).lastIndexOf(10, n) + 1;
                String string = ((String)object).substring(n3, n);
                String string2 = string.substring(0, string.indexOf(35));
                object2 = "\n" + string2 + "raise NotImplementedError(\"\u5f85\u5b9e\u73b0\uff1a\u89c1 TASK.md \u5951\u7ea6\")\n" + string2 + "# ";
            }
            object = ((String)object).substring(0, n) + object2 + ((String)object).substring(n2 + END.length());
        }
        if (this.fileName.endsWith(".c")) {
            object = "#include <stdlib.h>\n" + (String)object;
        }
        if (this.fileName.endsWith(".go")) {
            Map<String, String> map = Map.ofEntries(Map.entry("fmt", "fmt.Errorf"), Map.entry("strconv", "strconv.ParseInt"), Map.entry("math", "math.MaxInt64"), Map.entry("os", "os.Open"), Map.entry("bufio", "bufio.NewScanner"), Map.entry("sort", "sort.Strings"), Map.entry("errors", "errors.Is"), Map.entry("io", "io.EOF"), Map.entry("bytes", "bytes.NewReader"), Map.entry("encoding/json", "json.NewDecoder"), Map.entry("sync", "sync.WaitGroup{}"), Map.entry("context", "context.Background"), Map.entry("time", "time.Second"), Map.entry("net/http", "http.MethodGet"), Map.entry("net/http/httptest", "httptest.NewServer"));
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (!this.solution.contains("\"" + (String)entry.getKey() + "\"")) continue;
                object = (String)object + "\nvar _ = " + (String)entry.getValue() + "\n";
            }
        }
        return object;
    }

    public String answerMarkdown() {
        String string = this.fileName.endsWith(".java") ? "java" : (this.fileName.endsWith(".py") ? "python" : (this.fileName.endsWith(".go") ? "go" : (this.fileName.endsWith(".c") ? "c" : "vue")));
        return "# \u53c2\u8003\u7b54\u6848\n\n\u8fd9\u662f\u4e00\u79cd\u53c2\u8003\u5b9e\u73b0\uff0c\u4e0d\u662f\u552f\u4e00\u89e3\uff1b\u662f\u5426\u6ee1\u8db3\u9a8c\u6536\u4ecd\u9700\u8fd0\u884c\u6d4b\u8bd5\u3002\n\n## " + this.fileName + "\n```" + string + "\n" + this.answerCode() + "\n```\n\n## \u5b9e\u73b0\u89e3\u91ca\u4e0e\u8fb9\u754c\n" + this.explanation + "\n";
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        linkedHashMap.putAll(JavaMaterials.all());
        linkedHashMap.putAll(PythonMaterials.all());
        linkedHashMap.putAll(GoMaterials.all());
        linkedHashMap.putAll(CMaterials.all());
        linkedHashMap.putAll(VueMaterials.all());
        linkedHashMap.putAll(SpringMaterials.all());
        linkedHashMap.replaceAll(ExerciseNames::material);
        return Map.copyOf(linkedHashMap);
    }
}
