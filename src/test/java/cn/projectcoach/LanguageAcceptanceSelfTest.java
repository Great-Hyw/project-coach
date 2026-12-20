package cn.projectcoach;

import java.nio.file.*;
import java.util.*;

public final class LanguageAcceptanceSelfTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("coach-language-selftest-");
        try {
            Path exercise = Files.createDirectories(root.resolve("src/exercise"));
            Files.writeString(exercise.resolve("practice.py"), "def total(a,b): return a+b\n");
            Files.writeString(exercise.resolve("acceptance_test.py"), "import unittest\nfrom practice import total\nclass Cases(unittest.TestCase):\n def test_total(self): self.assertEqual(total(2,3),5); self.assertEqual(total(-2,3),1)\n");
            Files.writeString(exercise.resolve("ANSWER.md"), "MUST NOT READ OR RUN");
            String good = LanguageAcceptance.run(exercise,"Python","practice.py","python-selftest",root);
            check(good.contains("\nPASS："),good);
            Files.writeString(exercise.resolve("practice.py"), "def total(a,b): return 5\n");
            String bad = LanguageAcceptance.run(exercise,"Python","practice.py","python-selftest",root);
            check(bad.contains("NOT PASSED") && bad.contains("AssertionError"),bad);
            check(!Files.exists(exercise.resolve("__pycache__")),"learner files polluted");
            Files.writeString(exercise.resolve("acceptance_test.py"), "# no tests must fail\n");
            String empty = LanguageAcceptance.run(exercise,"Python","practice.py","python-selftest",root);
            check(empty.contains("NOT PASSED") && empty.contains("EXECUTED_TESTS=0"),"zero tests accepted");
            Path npm = Files.createDirectories(root.resolve("node_modules/npm/bin")).resolve("npm-cli.js");
            Files.writeString(npm,"// discovery only");
            check(LanguageAcceptance.npmCli(root.resolve("node.exe"), List.of(exercise,root)).equals(npm),"project npm not selected");
            Path venv = Files.createDirectories(root.resolve(System.getProperty("os.name").startsWith("Windows") ? ".venv/Scripts" : ".venv/bin")).resolve(System.getProperty("os.name").startsWith("Windows") ? "python.exe" : "python");
            Files.writeString(venv,"discovery only");
            check(LanguageAcceptance.python(List.of(exercise,root)).equals(venv),"venv preference missing");
            check(LanguageAcceptance.ancestors(exercise,root).getLast().equals(root),"project boundary not honored");
            Files.writeString(exercise.resolve("main.c"),"int main(void){return 0;}");
            String missing = LanguageAcceptance.run(exercise,"C","main.c","c-selftest",root);
            check(missing.contains("NOT PASSED") && !missing.contains("\nPASS："),"missing compiler/test asset accepted");
            System.out.println("PASS: real Python correct/wrong assertions, temp isolation, project venv/npm lookup, missing C tool/assets rejected");
        } finally {
            try (var paths=Files.walk(root)) { for(Path path:paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path); }
        }
    }
    private static void check(boolean ok,String message) {if(!ok)throw new AssertionError(message);}
}
