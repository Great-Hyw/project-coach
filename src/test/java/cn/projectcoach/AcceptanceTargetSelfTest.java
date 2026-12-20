package cn.projectcoach;

import java.nio.file.*;
import java.util.Comparator;

public final class AcceptanceTargetSelfTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("coach-target-");
        try {
            Path dir = Files.createDirectories(root.resolve("exercise/domain/deep"));
            Path exercise = root.resolve("exercise");
            Files.writeString(exercise.resolve(PracticeCleanup.MARKER), PracticeCleanup.SIGNATURE);
            Files.writeString(exercise.resolve("Current.java"), "class Current {}");
            Files.writeString(exercise.resolve("run_acceptance.py"), "STACK='Java'\nSOURCE='Current.java'\nID='java-arrays'\nraise Exception('must not execute metadata')\n");
            var target = AcceptanceTarget.find(dir.resolve("Any.java"));
            if (!target.directory().equals(exercise) || !target.stack().equals("Java") || !target.source().equals("Current.java")) throw new AssertionError("wrong exercise");
            Files.writeString(exercise.resolve("run_acceptance.py"), "STACK='Java'\nSOURCE='../Other.java'\nID='java-arrays'\n");
            try { AcceptanceTarget.find(dir.resolve("Any.java")); throw new AssertionError("unsafe source accepted"); }
            catch (java.io.IOException expected) { }
            Files.delete(exercise.resolve("run_acceptance.py"));
            try { AcceptanceTarget.find(dir.resolve("Any.java")); throw new AssertionError("missing tests accepted"); }
            catch (java.io.IOException expected) { }
            System.out.println("PASS: current exercise location, metadata-only discovery, unsafe/missing assets rejected");
        } finally {
            try (var paths = Files.walk(root)) { for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p); }
        }
    }
}
