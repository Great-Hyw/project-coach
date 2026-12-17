package cn.projectcoach;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Test-only fixture export; never changes the learner-facing generator. */
public final class FixtureExport {
    private FixtureExport() {}

    public static void main(String[] args) throws IOException {
        String stack = null;
        boolean starter = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--stack" -> {
                    if (stack != null || ++i >= args.length) throw usage();
                    stack = args[i];
                }
                case "--starter" -> starter = true;
                default -> throw usage();
            }
        }
        Curriculum curriculum = Curriculum.builtin();
        String selectedStack = stack;
        List<Curriculum.Entry> selected = curriculum.entries().stream()
            .filter(entry -> selectedStack == null || entry.stack().equalsIgnoreCase(selectedStack))
            .toList();
        if (selected.isEmpty()) throw new IllegalArgumentException("Unknown stack: " + selectedStack);
        Map<String, ExerciseMaterial> materials = ExerciseMaterial.all();
        Path root = Path.of("build", "fixtures").toAbsolutePath().normalize();
        for (Curriculum.Entry entry : selected) {
            Path directory = root.resolve(entry.id()).normalize();
            if (!directory.getParent().equals(root)) throw new IllegalArgumentException("Unsafe fixture ID");
            Map<String, String> files = new LinkedHashMap<>(PracticeFiles.generate(entry, "test-fixture"));
            if (!starter) {
                ExerciseMaterial material = materials.get(entry.id());
                if (material == null) throw new IllegalStateException("Missing answer: " + entry.id());
                files.put(entry.fileName(), material.answerCode());
                files.putAll(MaterialFiles.answers(entry.id()));
            }
            if (entry.fileName().endsWith(".java")) {
                files.replaceAll((name, text) -> ExerciseNames.rename(text, entry.id()));
                files = PracticePackages.files(files, PracticePackages.packageName("com.example", "exercise_fixture"));
            }
            files.put("FIXTURE-STATE.txt",
                "id=" + entry.id() + "\nstack=" + entry.stack() + "\nmode=" + (starter ? "starter" : "reference")
                    + "\nstatus=EXPORTED_NOT_EXECUTED\n"
                    + "This is an isolated test fixture, not learner work or passing evidence.\n"
                    + "Reference mode replaces implementation files only; assertions remain generated.\n"
                    + "Re-exporting changes this fixture in place; run each mode before exporting the next.\n");
            for (Map.Entry<String, String> file : files.entrySet()) {
                Path destination = directory.resolve(file.getKey()).normalize();
                if (!destination.startsWith(directory)) throw new IllegalArgumentException("Unsafe fixture path: " + file.getKey());
                Files.createDirectories(destination.getParent());
                Files.writeString(destination, file.getValue(), StandardCharsets.UTF_8);
            }
            System.out.println(entry.id() + " " + (starter ? "starter" : "reference")
                + " EXPORTED_NOT_EXECUTED " + files.size() + " files -> " + directory);
        }
        System.out.println("Exported " + selected.size() + " fixtures; no acceptance tests executed.");
    }

    private static IllegalArgumentException usage() {
        return new IllegalArgumentException("Usage: FixtureExport [--stack Java|C|Python|Go|Spring|Vue] [--starter]");
    }
}
