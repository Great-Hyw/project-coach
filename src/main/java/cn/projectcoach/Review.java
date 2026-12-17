/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.Exercises;

public final class Review {
    private Review() {
    }

    public static String inspect(Exercises.Exercise exercise, String string2) {
        if (string2 == null || string2.isBlank()) {
            return "\u6ca1\u6709\u53ef\u68c0\u67e5\u7684\u4ee3\u7801\u3002\u8bf7\u6253\u5f00\u4e00\u4e2a\u6e90\u7801\u6587\u4ef6\u3002";
        }
        StringBuilder stringBuilder = new StringBuilder("# \u8f85\u52a9\u68c0\u67e5\u62a5\u544a\uff08\u4e0d\u662f\u81ea\u52a8\u5224\u5b9a\u901a\u8fc7\uff09\n\n");
        stringBuilder.append("\u4efb\u52a1\uff1a").append(exercise.title()).append("\n\u8303\u56f4\uff1a\u4ec5\u5f53\u524d\u7f16\u8f91\u5668\u5feb\u7167\uff0c\u4e0d\u4ee3\u8868\u6574\u4e2a\u9879\u76ee\u3002\n\n");
        for (String string3 : exercise.clues()) {
            stringBuilder.append(string2.contains(string3) ? "[\u53d1\u73b0\u6587\u672c\u7ebf\u7d22] " : "[\u672a\u53d1\u73b0\u6587\u672c\u7ebf\u7d22] ").append(string3).append('\n');
        }
        if (string2.contains("TODO") || string2.contains("UnsupportedOperationException") || string2.contains("NotImplementedError")) {
            stringBuilder.append("\n[\u63d0\u9192] \u5b58\u5728 TODO \u6216\u672a\u5b9e\u73b0\u5f02\u5e38\uff0c\u8bf7\u68c0\u67e5\u662f\u5426\u4ecd\u6709\u5360\u4f4d\u5b9e\u73b0\u3002\n");
        }
        stringBuilder.append("\n\u6587\u672c\u53ef\u80fd\u6765\u81ea\u6ce8\u91ca\u3001\u5b57\u7b26\u4e32\u6216\u4e0d\u53ef\u8fbe\u4ee3\u7801\uff0c\u4e0d\u80fd\u8bc1\u660e\u5b9e\u73b0\u6b63\u786e\uff1b\u672a\u53d1\u73b0\u4e5f\u4e0d\u4ee3\u8868\u9519\u8bef\u3002\n\n## \u5f85\u9a8c\u8bc1\u7684\u9a8c\u6536\u9879\n");
        exercise.acceptance().forEach(string -> stringBuilder.append("- [\u5f85\u9a8c\u8bc1] ").append((String)string).append('\n'));
        return stringBuilder.append("\n\u672c\u63d2\u4ef6\u5c1a\u672a\u81ea\u52a8\u6267\u884c\u6d4b\u8bd5\uff0c\u4e5f\u672a\u9a8c\u8bc1\u6b7b\u9501\u3001\u4e8b\u52a1\u9694\u79bb\u6216\u6570\u636e\u7ade\u4e89\u3002\u8bf7\u8fd0\u884c\u4efb\u52a1\u4e2d\u7684\u6d4b\u8bd5\u5e76\u8bb0\u5f55\u7ed3\u679c\u3002\n").toString();
    }
}

