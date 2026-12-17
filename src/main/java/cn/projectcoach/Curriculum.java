/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import cn.projectcoach.Exercises;
import cn.projectcoach.FoundationExercises;
import cn.projectcoach.LanguageExercises;
import cn.projectcoach.SpringAllExercises;
import cn.projectcoach.Technology;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Curriculum {
    private final List<Entry> entries;

    public Curriculum(List<Entry> list) {
        this.entries = List.copyOf(list);
        HashSet<String> hashSet = new HashSet<String>();
        for (Entry entry : list) {
            if (hashSet.add(entry.id())) continue;
            throw new IllegalArgumentException("Duplicate exercise ID: " + entry.id());
        }
    }

    public List<Entry> entries() {
        return this.entries;
    }

    public List<String> stacks() {
        return this.entries.stream().map(Entry::stack).distinct().toList();
    }

    public List<String> chapters(String string) {
        return this.entries.stream().filter(entry -> entry.stack().equals(string)).map(Entry::chapter).distinct().toList();
    }

    public List<String> points(String string, String string2) {
        return this.entries.stream().filter(entry -> entry.stack().equals(string) && entry.chapter().equals(string2)).map(Entry::point).distinct().toList();
    }

    public List<Entry> find(String string, String string2, String string3) {
        return this.entries.stream().filter(entry -> entry.stack().equals(string) && entry.chapter().equals(string2) && entry.point().equals(string3)).toList();
    }

    public static Curriculum builtin() {
        ArrayList<Entry> arrayList = new ArrayList<Entry>(FoundationExercises.entries());
        arrayList.addAll(SpringAllExercises.entries());
        arrayList.addAll(LanguageExercises.entries());
        int n = 0;
        for (Exercises.Exercise object2 : Exercises.all()) {
            String string = switch (object2.stack()) {
                case "Java", "C" -> "\u591a\u7ebf\u7a0b\u4e0e\u5e76\u53d1";
                case "Spring" -> "\u4e8b\u52a1\u4e0e\u6570\u636e\u4e00\u81f4\u6027";
                default -> "\u5f02\u6b65\u4e0e\u72b6\u6001\u7ba1\u7406";
            };
            String string2 = switch (object2.stack()) {
                case "Java" -> {
                    if (object2.title().startsWith("\u5e76\u53d1\u5e93\u5b58")) {
                        yield "Inventory.java";
                    }
                    yield "RequestCounter.java";
                }
                case "C" -> "main.c";
                case "Vue" -> "Practice.vue";
                default -> "IMPLEMENTATION.txt";
            };
            arrayList.add(new Entry("legacy-" + n++, object2.stack(), string, object2.topic(), string2, object2));
        }
        Map<String, ExerciseMaterial> map = ExerciseMaterial.all();
        ArrayList<Entry> arrayList2 = new ArrayList<Entry>();
        for (Entry entry : arrayList) {
            Object object = (ExerciseMaterial)map.get(entry.id());
            if (object == null) {
                throw new IllegalStateException("Missing authored material: " + entry.id());
            }
            Exercises.Exercise exercise = entry.exercise();
            Exercises.Exercise exercise2 = new Exercises.Exercise(exercise.stack(), exercise.topic(), exercise.title(), exercise.requirement(), exercise.acceptance(), exercise.clues(), ((ExerciseMaterial)object).starterCode());
            arrayList2.add(new Entry(entry.id(), entry.stack(), entry.chapter(), entry.point(), ((ExerciseMaterial)object).fileName(), exercise2));
        }
        return new Curriculum(arrayList2);
    }

    public record Entry(String id, String stack, String chapter, String point, String fileName, Exercises.Exercise exercise) {
        public Entry {
            Objects.requireNonNull(exercise);
            if (!id.matches("[a-z0-9-]+") || fileName.contains("/") || fileName.contains("\\") || fileName.equals("..")) {
                throw new IllegalArgumentException("Unsafe catalog identifier or filename");
            }
            if (!stack.equals(exercise.stack())) {
                throw new IllegalArgumentException("Stack mismatch");
            }
        }

        @Override
        public String toString() {
            return this.exercise.title();
        }

        public String markdown(String string) {
            return this.exercise.markdown(string) + "\n## \u5b66\u4e60\u8def\u5f84\n" + this.stack + " \u2192 " + this.chapter + " \u2192 " + this.point + "\n\u9898\u76ee ID\uff1a" + this.id + "\n\n\u73af\u5883\u57fa\u7ebf\uff1a" + Technology.named(this.stack).baseline() + "\n\u4f53\u7cfb\u8def\u7ebf\uff1a" + Technology.named(this.stack).goal() + "\n" + (this.fileName.endsWith(".java") ? ExerciseNames.rename(ParameterDocs.markdown(this.id), this.id) : ParameterDocs.markdown(this.id));
        }
    }
}
