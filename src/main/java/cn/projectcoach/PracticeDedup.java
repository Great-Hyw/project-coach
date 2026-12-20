package cn.projectcoach;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.vfs.VirtualFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.regex.Pattern;

/** Only marked direct-child exercise folders are inspected; existing learner work is never written. */
final class PracticeDedup {
    private PracticeDedup() {}

    static String task(String id, String markdown) {
        return "<!-- project-coach-exercise: " + id + " -->\n" + markdown;
    }

    static String aiId(AiExercise exercise) {
        try {
            String content = exercise.title() + "\u0000" + exercise.task() + "\u0000" + exercise.file()
                    + "\u0000" + exercise.starter() + "\u0000" + exercise.answer();
            return "ai-" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(content.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static Path find(Project project, VirtualFile selectedRoot, String id) throws IOException {
        List<Path> roots = new ArrayList<>();
        if (project.getBasePath() != null) roots.add(Path.of(project.getBasePath()));
        for (VirtualFile root : ProjectRootManager.getInstance(project).getContentSourceRoots()) roots.add(Path.of(root.getPath()));
        if (selectedRoot != null) roots.add(Path.of(selectedRoot.getPath()));
        return find(roots, id);
    }

    static Path find(List<Path> roots, String id) throws IOException {
        if (!id.matches("[a-z0-9-]+")) throw new IllegalArgumentException("Unsafe exercise ID");
        for (Path root : roots.stream().distinct().toList()) {
            for (String name : List.of("project_coach_practice", "project-coach-practice")) {
                Path directory = root.resolve(name);
                if (!ordinaryDirectory(directory)) continue;
                try (var children = Files.list(directory)) {
                    for (Path child : children.sorted().toList()) {
                        if (!child.getFileName().toString().matches("exercise_(?:[0-9a-f]{32})|exercise-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) continue;
                        if (!ordinaryDirectory(child)) continue;
                        Path marker = child.resolve(".project-coach-generated"), task = child.resolve("TASK.md");
                        if (!smallFile(marker) || !Files.readString(marker).equals("cn.projectcoach.idea:practice:v1") || !smallFile(task)) continue;
                        String text = Files.readString(task);
                        if (matches(text, id)) return child;
                    }
                }
            }
        }
        return null;
    }

    private static boolean ordinaryDirectory(Path directory) throws IOException {
        return !Files.isSymbolicLink(directory) && Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                && directory.toAbsolutePath().normalize().equals(directory.toRealPath());
    }

    private static boolean smallFile(Path file) throws IOException {
        return !Files.isSymbolicLink(file) && Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && Files.size(file) <= 262144;
    }

    static boolean matches(String text, String id) {
        return text.contains("<!-- project-coach-exercise: " + id + " -->")
                || Pattern.compile("(?m)^题目 ID[：:]\\s*" + Pattern.quote(id) + "\\s*$").matcher(text).find();
    }
}
