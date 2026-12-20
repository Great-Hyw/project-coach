package cn.projectcoach;

import java.nio.file.*;
import java.util.Comparator;

public final class AcceptanceReportSelfTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("coach-report-test-");
        try {
            Path exercise = Files.createDirectories(root.resolve("src/practice/exercise"));
            Files.writeString(root.resolve("pom.xml"), "<project/>");
            var target = new AcceptanceTarget.Target(exercise, "Java", "Current.java", "java-test");
            var plan = AcceptancePlan.discover(target, root);
            if (!plan.configuration().equals(root.resolve("pom.xml"))) throw new AssertionError("project build config not found");
            String pass = AcceptanceReport.format(target, plan, "\nPASS：assertions\n", 40);
            if (!pass.contains("**通过现有断言**") || !pass.contains("## 2.") || !pass.contains("Current.java")) throw new AssertionError("unstructured report");
            if (!pass.startsWith("# ✅ 验收通过") || !pass.contains("<details>")) throw new AssertionError("result not foregrounded");
            Path path = AcceptanceReport.save(exercise, pass);
            AcceptanceReport.save(exercise, "updated");
            if (!Files.readString(path).equals("updated")) throw new AssertionError("report not replaced");
            if (!path.getParent().equals(exercise)) throw new AssertionError("report scattered");
            try (var files = Files.list(exercise)) { if (files.count() != 1) throw new AssertionError("report duplicates"); }
            String fail = AcceptanceReport.format(target, plan, "\nNOT PASSED\n", 50);
            if (!fail.contains("未通过 / 未完成")) throw new AssertionError("failure counted as pass");
            try { AcceptancePlan.discover(new AcceptanceTarget.Target(exercise, "C", "Current.java", "c-test"), root); throw new AssertionError("wrong language accepted"); }
            catch (java.io.IOException expected) { }
            System.out.println("PASS: project discovery, wrong-language rejection, structured report, in-exercise update without duplicates");
        } finally {
            try (var files = Files.walk(root)) { for (Path p : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p); }
        }
    }
}
