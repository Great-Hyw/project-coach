/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import cn.projectcoach.MaterialFiles;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class PracticeCleanup {
    public static final String MARKER = ".project-coach-generated";
    public static final String SIGNATURE = "cn.projectcoach.idea:practice:v1";
    private static final Set<String> SOURCES = Set.of("Inventory.java", "RequestCounter.java", "Practice.java", "main.c", "Practice.vue", "IMPLEMENTATION.txt", "main.go", "practice.py");

    private PracticeCleanup() {
    }

    private static final class CatalogWhitelist {
        private static final Set<String> sources;
        private static final Set<String> allowed;
        static {
            Set<String> sourceNames = new HashSet<>(SOURCES);
            Set<String> allowedNames = new HashSet<>(Set.of("TASK.md", "EVIDENCE.md", "ANSWER.md", "ACCEPTANCE-REPORT.md", "pom.xml", MARKER));
            // Lazy holder avoids initializing the catalog while this class is loading.
            for (var entry : ExerciseMaterial.all().entrySet()) {
                sourceNames.add(entry.getValue().fileName());
                allowedNames.addAll(MaterialFiles.starters(entry.getKey()).keySet());
                allowedNames.addAll(AcceptanceFiles.files(entry.getKey()).keySet());
            }
            sources = Set.copyOf(sourceNames);
            allowedNames.addAll(sourceNames);
            allowed = Set.copyOf(allowedNames);
        }
    }

    public static List<Candidate> scan(Path path) throws IOException {
        ArrayList<Candidate> arrayList = new ArrayList<Candidate>();
        for (Path path2 : PracticeCleanup.safeRoots(path)) {
            try (Stream<Path> stream = Files.list(path2);){
                for (Path path3 : stream.sorted().toList()) {
                    Candidate candidate = PracticeCleanup.inspect(path2, path3);
                    if (candidate == null) continue;
                    arrayList.add(candidate);
                }
            }
        }
        return List.copyOf(arrayList);
    }

    public static String diagnostics(Path path) throws IOException {
        List<Path> roots = PracticeCleanup.safeRoots(path);
        if (roots.isEmpty()) {
            return "\u5f53\u524d\u9879\u76ee\u4e0b\u5c1a\u65e0 project_coach_practice \u6216 project-coach-practice \u76ee\u5f55\uff1b\u8bf7\u786e\u8ba4\u6253\u5f00\u7684\u662f\u751f\u6210\u7ec3\u4e60\u7684\u9879\u76ee\u3002";
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Path path2 : roots) {
            try (Stream<Path> stream = Files.list(path2);){
                for (Path path3 : stream.sorted().limit(30L).toList()) {
                    if (PracticeCleanup.inspect(path2, path3) != null) continue;
                    arrayList.add(path2.getFileName() + "/" + path3.getFileName() + "\uff1a" + PracticeCleanup.skipReason(path2, path3));
                }
            }
        }
        return arrayList.isEmpty() ? "\u7ec3\u4e60\u76ee\u5f55\u4e3a\u7a7a\u3002" : String.join((CharSequence)"\n", arrayList) + "\n\u4e3a\u9632\u8bef\u5220\uff0c\u672a\u6269\u5927\u5230\u4efb\u610f\u6587\u4ef6\uff1b\u53ef\u63d0\u4f9b\u4e0a\u8ff0\u76ee\u5f55\u548c\u6587\u4ef6\u5217\u8868\u7ee7\u7eed\u5b9a\u4f4d\u3002";
    }

    private static String skipReason(Path path, Path path3) throws IOException {
        if (Files.isSymbolicLink(path3)) {
            return "\u7b26\u53f7\u94fe\u63a5\uff0c\u62d2\u7edd\u8ddf\u968f\u3002";
        }
        if (!Files.isDirectory(path3, LinkOption.NOFOLLOW_LINKS)) {
            return "\u4e0d\u662f\u7ec3\u4e60\u76ee\u5f55\u3002";
        }
        if (!PracticeCleanup.isExerciseName(path, path3)) {
            return "\u76ee\u5f55\u540d\u4e0d\u7b26\u5408\u8be5\u6839\u76ee\u5f55\u7684\u7ec3\u4e60\u547d\u540d\u89c4\u5219\u3002";
        }
        ArrayList arrayList = new ArrayList();
        try (Stream<Path> stream = Files.walk(path3, 3, new FileVisitOption[0]);){
            for (Path path4 : stream.filter(path2 -> !path2.equals(path3)).toList()) {
                String string = path3.relativize(path4).toString().replace('\\', '/');
                if (Files.isSymbolicLink(path4)) {
                    String string2 = "\u542b\u94fe\u63a5\uff1a" + string;
                    return string2;
                }
                if (CatalogWhitelist.allowed.contains(string) || Set.of("domain", "store").contains(string)) continue;
                arrayList.add(string);
            }
        }
        if (!arrayList.isEmpty()) {
            return "\u542b\u975e\u767d\u540d\u5355\u6587\u4ef6/\u76ee\u5f55\uff1a" + String.join((CharSequence)"\u3001", arrayList);
        }
        if (!Files.exists(path3.resolve("TASK.md"), new LinkOption[0])) {
            return "\u7f3a\u5c11\u9898\u9762\uff0c\u53ef\u80fd\u751f\u6210\u4e2d\u65ad\u3002";
        }
        if (!Files.exists(path3.resolve("EVIDENCE.md"), new LinkOption[0])) {
            return "\u7f3a\u5c11\u8bc1\u636e\u6587\u4ef6\uff0c\u53ef\u80fd\u751f\u6210\u4e2d\u65ad\u3002";
        }
        if (Files.exists(path3.resolve(MARKER), new LinkOption[0]) && !PracticeCleanup.smallText(path3.resolve(MARKER)).equals(SIGNATURE)) {
            return "\u63d2\u4ef6\u6807\u8bb0\u5185\u5bb9\u65e0\u6548\u3002";
        }
        return "\u6e90\u7801\u6570\u91cf\u6216\u65e7\u7248\u683c\u5f0f\u4e0d\u5339\u914d\uff1b\u4fdd\u7559\u6587\u4ef6\u4ee5\u9632\u8bef\u5220\u3002";
    }

    private static List<Path> safeRoots(Path path) throws IOException {
        Path path2 = path.toRealPath(new LinkOption[0]);
        ArrayList<Path> roots = new ArrayList<>();
        for (String name : List.of("project_coach_practice", "project-coach-practice")) {
            Path path3 = path2.resolve(name);
            if (!Files.exists(path3, LinkOption.NOFOLLOW_LINKS)) continue;
            if (Files.isSymbolicLink(path3) || !Files.isDirectory(path3, LinkOption.NOFOLLOW_LINKS) || !path3.toRealPath(new LinkOption[0]).equals(path3)) {
                throw new IOException("\u7ec3\u4e60\u6839\u76ee\u5f55\u4e0d\u662f\u666e\u901a\u76ee\u5f55\uff0c\u62d2\u7edd\u6e05\u7406\u3002");
            }
            roots.add(path3);
        }
        return List.copyOf(roots);
    }

    private static boolean isExerciseName(Path root, Path directory) {
        String pattern = root.getFileName().toString().equals("project_coach_practice")
                ? "exercise_[0-9a-f]{32}"
                : "exercise-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
        return directory.getFileName().toString().matches(pattern);
    }

    private static Candidate inspect(Path path, Path path3) throws IOException {
        boolean bl;
        String string;
        List<Path> list;
        if (!path.equals(path3.getParent()) || !PracticeCleanup.isExerciseName(path, path3)) {
            return null;
        }
        if (Files.isSymbolicLink(path3) || !Files.isDirectory(path3, LinkOption.NOFOLLOW_LINKS) || !path3.toRealPath(new LinkOption[0]).equals(path3)) {
            return null;
        }
        try (Stream<Path> stream = Files.walk(path3, 3, new FileVisitOption[0]);){
            list = stream.filter(path2 -> !path2.equals(path3)).sorted().toList();
        }
        Set<String> names = new HashSet<>();
        for (Path object : list) {
            if (Files.isSymbolicLink(object) || !object.toRealPath(new LinkOption[0]).equals(object)) {
                return null;
            }
            String string2 = path3.relativize(object).toString().replace('\\', '/');
            if (Files.isDirectory(object, LinkOption.NOFOLLOW_LINKS)) {
                if (Set.of("domain", "store").contains(string2)) continue;
                return null;
            }
            if (!Files.isRegularFile(object, LinkOption.NOFOLLOW_LINKS)) {
                return null;
            }
            names.add(string2);
        }
        if (!names.contains("TASK.md")) {
            return null;
        }
        long l = names.stream().filter(CatalogWhitelist.sources::contains).count();
        if (l != 1L) {
            return null;
        }
        Iterator bl2 = names.iterator();
        while (bl2.hasNext()) {
            string = (String)bl2.next();
            if (CatalogWhitelist.allowed.contains(string)) continue;
            return null;
        }
        boolean bl3 = bl = !names.contains(MARKER);
        if (!bl) {
            if (!PracticeCleanup.smallText(path3.resolve(MARKER)).equals(SIGNATURE)) {
                return null;
            }
        } else {
            string = PracticeCleanup.smallText(path3.resolve("TASK.md"));
            if (!(string.startsWith("# ") && string.contains("## \u573a\u666f\u4e0e\u4efb\u52a1") && string.contains("## \u9a8c\u6536\u6e05\u5355") && string.contains("## \u63d0\u4ea4\u8bc1\u636e"))) {
                return null;
            }
            if (names.contains("EVIDENCE.md") && !PracticeCleanup.smallText(path3.resolve("EVIDENCE.md")).startsWith("# \u4eba\u5de5\u6d4b\u8bd5\u8bc1\u636e")) {
                return null;
            }
        }
        return new Candidate(path3, list, bl);
    }

    private static String smallText(Path path) throws IOException {
        if (Files.size(path) > 262144L) {
            return "";
        }
        return Files.readString(path);
    }

    public static void delete(Path path, Candidate candidate) throws IOException {
        Path path2 = PracticeCleanup.safeRoots(path).stream()
                .filter(root -> root.equals(candidate.directory().getParent())).findFirst().orElse(null);
        if (path2 == null) {
            throw new IOException("\u7ec3\u4e60\u76ee\u5f55\u5df2\u4e0d\u5b58\u5728\u3002");
        }
        Candidate candidate2 = PracticeCleanup.inspect(path2, candidate.directory());
        if (candidate2 == null || !candidate2.files().equals(candidate.files()) || candidate2.legacy() != candidate.legacy()) {
            throw new IOException("\u76ee\u5f55\u5185\u5bb9\u6216\u5f52\u5c5e\u5df2\u53d8\u5316\uff0c\u8bf7\u91cd\u65b0\u9884\u89c8\u3002");
        }
        for (Path path3 : candidate2.files().stream().sorted(Comparator.comparingInt(Path::getNameCount).reversed()).toList()) {
            Files.delete(path3);
        }
        Files.delete(candidate2.directory());
        // Only remove the generated container when empty; never climb into the source root.
        try {
            Files.delete(path2);
        } catch (java.nio.file.DirectoryNotEmptyException retained) {
            // Other exercises or user files still belong here.
        }
    }

    public record Candidate(Path directory, List<Path> files, boolean legacy) {
        public Candidate {
            files = List.copyOf(files);
        }

        @Override
        public String toString() {
            return String.valueOf(this.directory.getFileName()) + (this.legacy ? "\uff08\u65e7\u7248\u683c\u5f0f\u8bc6\u522b\uff09" : "\uff08\u63d2\u4ef6\u6807\u8bb0\uff09");
        }
    }
}
