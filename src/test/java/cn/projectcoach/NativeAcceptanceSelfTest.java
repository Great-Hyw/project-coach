package cn.projectcoach;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public final class NativeAcceptanceSelfTest {
    public static void main(String[] args) throws Exception {
        Path jdk = Path.of(System.getProperty("java.home"));
        if (args.length == 1 && args[0].equals("--java-starters")) {
            int rejected = 0;
            for (var entry : Curriculum.builtin().entries()) {
                if (!entry.stack().equals("Java")) continue;
                Path exercise = Files.createTempDirectory("coach-java-starter-");
                try {
                    var files = PracticePackages.files(PracticeFiles.generate(entry, "基础"), "example.current");
                    for (var item : files.entrySet()) {
                        Path destination = exercise.resolve(item.getKey());
                        Files.createDirectories(destination.getParent());
                        Files.writeString(destination, item.getValue());
                    }
                    String result = NativeAcceptance.run(exercise, "Java", entry.fileName(), jdk);
                    Files.writeString(Path.of("build", entry.id() + "-native-starter.log"), result);
                    check(result.contains("NOT PASSED") && !result.contains("\nPASS："), entry.id() + ": unfinished implementation passed");
                    rejected++;
                    System.out.println("REJECTED native starter " + entry.id());
                } finally {
                    try (var paths = Files.walk(exercise)) {
                        for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
                    }
                }
            }
            check(rejected == 22, "Unexpected Java starter count: " + rejected);
            System.out.println("PASS native unfinished Java rejected: " + rejected);
            return;
        }
        if (args.length == 2 && args[0].equals("--fixtures")) {
            int count = 0;
            for (var entry : Curriculum.builtin().entries()) {
                if (!entry.stack().equals(args[1])) continue;
                String result = NativeAcceptance.run(Path.of("build/fixtures", entry.id()), entry.stack(), entry.fileName(), jdk);
                Files.writeString(Path.of("build", entry.id() + "-native.log"), result);
                check(result.contains("\nPASS："), entry.id() + ": " + result);
                count++;
                System.out.println("PASS native " + entry.stack() + " " + entry.id());
            }
            check(count > 0, "No fixtures selected");
            System.out.println("PASS native fixtures " + args[1] + ": " + count);
            return;
        }
        if (args.length == 2) {
            String result = NativeAcceptance.run(Path.of(args[0]), "Spring", args[1], jdk);
            System.out.println(result);
            check(result.contains("\nPASS："), "Spring fixture did not pass");
            return;
        }
        Path exercise = Files.createTempDirectory("coach-native-selftest-");
        try {
            String good = "package example.current; public class SumExercise { static int sum(int a,int b) { return a+b; } }";
            Files.writeString(exercise.resolve("SumExercise.java"), good);
            Files.writeString(exercise.resolve("Acceptance.java"), "package example.current; public class Acceptance { public static void main(String[] args) { assert SumExercise.sum(2,3)==5; assert SumExercise.sum(-2,3)==1; } }");
            Files.writeString(exercise.resolve("ANSWER.md"), "REFERENCE MUST NOT BE EXECUTED");
            Files.writeString(exercise.resolve("Acceptance.java"), "package example.old; public class Acceptance { public static void main(String[] args) { assert SumExercise.sum(2,3)==5; assert SumExercise.sum(-2,3)==1; } }");
            String pass = NativeAcceptance.run(exercise, "Java", "SumExercise.java", jdk);
            check(pass.contains("\nPASS："), pass);
            check(pass.contains("### 阶段 1") && pass.contains("### 阶段 2") && pass.contains("| 退出码 | 超时 | 耗时 |"), "missing stage report");
            String releasePass = NativeAcceptance.run(exercise, "Java", "SumExercise.java", jdk, 17);
            check(releasePass.contains("\nPASS：") && releasePass.contains("--release 17"), releasePass);
            Files.writeString(exercise.resolve("SumExercise.java"), "package example.current; public class SumExercise { static int sum(int a,int b) { return java.util.List.of(a,b).getFirst(); } }");
            check(NativeAcceptance.run(exercise, "Java", "SumExercise.java", jdk, 17).contains("NOT PASSED"), "project release ignored");
            Files.writeString(exercise.resolve("SumExercise.java"), good);
            check(Files.readString(exercise.resolve("SumExercise.java")).equals(good), "current implementation modified");
            check(!Files.exists(exercise.resolve("example")), "compiled into learner directory");
            Files.writeString(exercise.resolve("SumExercise.java"), good.replace("return a+b", "return 5"));
            String fail = NativeAcceptance.run(exercise, "Java", "SumExercise.java", jdk);
            check(fail.contains("NOT PASSED") && !fail.contains("\nPASS："), fail);
            check(fail.contains("AssertionError"), "failure was not a business assertion");
            Files.delete(exercise.resolve("Acceptance.java"));
            check(NativeAcceptance.run(exercise, "Java", "SumExercise.java", jdk).contains("NOT PASSED"), "missing tests accepted");
            Path reports = Files.createDirectory(exercise.resolve("reports"));
            Path xml = reports.resolve("TEST-Sample.xml");
            Files.writeString(xml, "<testsuite tests='2' failures='0' errors='0' skipped='1'><testcase classname='Sample' name='works'/><testcase classname='Sample' name='later'><skipped/></testcase></testsuite>");
            var parse = NativeAcceptance.class.getDeclaredMethod("executedTests", Path.class, StringBuilder.class);
            parse.setAccessible(true);
            var details = new StringBuilder();
            check((int)parse.invoke(null, reports, details) == 1, "JUnit skipped count");
            check(details.toString().contains("| Sample | works | 通过 |") && details.toString().contains("| Sample | later | 跳过 |"), "JUnit case detail missing");
            Files.writeString(xml, "<testsuite tests='1' failures='1' errors='0' skipped='0'><testcase classname='Sample' name='wrong'><failure/></testcase></testsuite>");
            try { parse.invoke(null, reports, new StringBuilder()); throw new AssertionError("JUnit failure accepted"); }
            catch (java.lang.reflect.InvocationTargetException expected) { check(expected.getCause() instanceof java.io.IOException, "wrong failure"); }
            System.out.println("PASS: native Java package/correct/broken/missing/release checks; JUnit pass/fail/skipped detail; no Python");
        } finally {
            try (var paths = Files.walk(exercise)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
