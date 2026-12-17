/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import java.util.List;

public record Technology(String name, String kind, String baseline, String goal) {
    public static List<Technology> all() {
        return List.of(new Technology("Java", "\u8bed\u8a00", "JDK 21", "\u8bed\u6cd5 \u2192 \u5bf9\u8c61 \u2192 \u96c6\u5408/\u6cdb\u578b \u2192 IO/\u51fd\u6570\u5f0f \u2192 \u7f51\u7edc/\u5e76\u53d1"), new Technology("C", "\u8bed\u8a00", "C11\uff1bpthread \u7ec3\u4e60\u9700\u5bf9\u5e94\u5de5\u5177\u94fe", "\u7c7b\u578b/\u63a7\u5236\u6d41 \u2192 \u6570\u7ec4/\u6307\u9488 \u2192 \u5185\u5b58/\u7ed3\u6784\u4f53 \u2192 \u6587\u4ef6/\u6a21\u5757 \u2192 \u5e76\u53d1"), new Technology("Go", "\u8bed\u8a00", "Go 1.22+", "\u7c7b\u578b/\u51fd\u6570 \u2192 slice/map \u2192 \u65b9\u6cd5/\u63a5\u53e3 \u2192 \u9519\u8bef/\u8d44\u6e90 \u2192 \u6d4b\u8bd5/\u7f51\u7edc/\u5e76\u53d1"), new Technology("Python", "\u8bed\u8a00", "Python 3.11+", "\u7c7b\u578b/\u63a7\u5236\u6d41 \u2192 \u5bb9\u5668/\u51fd\u6570 \u2192 \u7c7b/\u6a21\u5757 \u2192 \u6587\u4ef6/\u8fed\u4ee3 \u2192 \u6d4b\u8bd5/\u5f02\u6b65"), new Technology("Spring", "\u6846\u67b6", "\u6309\u9879\u76ee Boot \u7248\u672c\uff1b\u5386\u53f2\u53c2\u8003\u9700\u8fc1\u79fb", "\u5bb9\u5668/\u914d\u7f6e \u2192 Web/\u6301\u4e45\u5316 \u2192 \u4e8b\u52a1/\u7f13\u5b58 \u2192 \u5b89\u5168/\u6d88\u606f/\u5fae\u670d\u52a1"), new Technology("Vue", "\u6846\u67b6", "Vue 3 Composition API", "\u6a21\u677f/\u54cd\u5e94\u5f0f \u2192 \u7ec4\u4ef6 \u2192 \u8868\u5355/\u8def\u7531 \u2192 \u72b6\u6001/\u7f51\u7edc \u2192 \u6d4b\u8bd5/\u5de5\u7a0b\u5316"));
    }

    public static Technology named(String string) {
        return Technology.all().stream().filter(technology -> technology.name().equals(string)).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown technology: " + string));
    }
}

