package cn.projectcoach;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public final class PracticeDedupTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("coach-dedup-");
        Path first = Files.createDirectories(root.resolve("module-a/src"));
        Path second = Files.createDirectories(root.resolve("module-b/src"));
        Path exercise = Files.createDirectories(first.resolve("project_coach_practice/exercise_" + UUID.randomUUID().toString().replace("-", "")));
        Files.writeString(exercise.resolve(".project-coach-generated"), "cn.projectcoach.idea:practice:v1");
        Files.writeString(exercise.resolve("TASK.md"), PracticeDedup.task("java-types", "task"));
        Files.writeString(exercise.resolve("JavaTypesExercise.java"), "learner answer must remain");
        if (!exercise.equals(PracticeDedup.find(List.of(second, first), "java-types"))) throw new AssertionError("cross-root duplicate not found");
        if (PracticeDedup.find(List.of(first), "java-branches") != null) throw new AssertionError("different exercise matched");
        if (!Files.readString(exercise.resolve("JavaTypesExercise.java")).equals("learner answer must remain")) throw new AssertionError("learner file changed");
        Files.writeString(exercise.resolve("TASK.md"), "# Task\n题目 ID：java-types\n");
        if (!exercise.equals(PracticeDedup.find(List.of(first), "java-types"))) throw new AssertionError("legacy metadata not found");
        Files.delete(exercise.resolve(".project-coach-generated"));
        if (PracticeDedup.find(List.of(first), "java-types") != null) throw new AssertionError("unmarked directory accepted");
        if (PracticeDedup.matches("题目 ID：java-types-extra\n", "java-types")) throw new AssertionError("partial ID accepted");
        try (var files = Files.walk(root)) {
            for (Path path : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(path);
        }
        System.out.println("PASS: cross-root duplicate lookup, legacy IDs, exact matching, unmarked rejection, learner preservation");
    }
}
