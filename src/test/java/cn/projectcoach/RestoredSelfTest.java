package cn.projectcoach;

import java.nio.file.*;
import java.util.*;

public final class RestoredSelfTest {
    public static void main(String[] args) throws Exception {
        var catalog = Curriculum.builtin();
        check(catalog.entries().size() == 95, "95 exercises");
        check(PracticeLocation.choices(new String[]{"module-b/src", "module-a/src", "module-b/src"})
                .equals(List.of("module-a/src", "module-b/src")), "source root choices sorted and unique");
        check(PracticeLocation.choices(new String[0]).isEmpty(), "no source root does not default to project root");
        Set<String> javaNames = new HashSet<>();
        Path root = Files.createTempDirectory("coach-selftest-");
        Path project = root;
        root = Files.createDirectories(project.resolve("module/src/main/java"));
        Path practice = Files.createDirectory(root.resolve(PracticePackages.ROOT));
        for (var entry : catalog.entries()) {
            String directory = PracticePackages.directory();
            String packageName = PracticePackages.packageName("com.example", directory);
            var files = PracticeFiles.generate(entry, "基础");
            if (entry.fileName().endsWith(".java")) {
                files = PracticePackages.files(files, packageName);
                for (var file : files.entrySet()) {
                    if (file.getKey().endsWith(".java")) check(file.getValue().contains("package " + packageName + ";"), entry.id()+" matching package");
                }
            }
            check(files.containsKey(entry.fileName()), entry.id()+" source");
            check(files.containsKey("run_acceptance.py"), entry.id()+" runner");
            check(files.get("TASK.md").contains("参数"), entry.id()+" parameters");
            check(!files.get(entry.fileName()).contains("/*<implement>*/"), entry.id()+" markers");
            if (entry.fileName().endsWith(".java")) {
                check(javaNames.add(entry.fileName()), entry.id()+" unique Java name");
                check(!files.get(entry.fileName()).matches("(?s).*\\bclass Practice\\b.*"), entry.id()+" old class");
            }
            Path dir = Files.createDirectory(practice.resolve(directory));
            for (var file : files.entrySet()) {
                Path destination = dir.resolve(file.getKey());
                Files.createDirectories(destination.getParent());
                Files.writeString(destination, file.getValue());
            }
            var candidates = PracticeCleanup.scan(root);
            check(candidates.size()==1, entry.id()+" cleanup detection");
            Files.writeString(dir.resolve("my-notes.txt"), "must retain");
            check(PracticeCleanup.scan(root).isEmpty(), "unknown file must block cleanup");
            Files.delete(dir.resolve("my-notes.txt"));
            PracticeCleanup.delete(root, PracticeCleanup.scan(root).getFirst());
            check(!Files.exists(dir), "cleanup round trip");
        }
        Path legacy = Files.createDirectory(root.resolve("project-coach-practice"));
        var sample = PracticeFiles.generate(catalog.entries().getFirst(), "基础");
        for (Path dir : List.of(practice.resolve(PracticePackages.directory()), legacy.resolve("exercise-" + UUID.randomUUID()))) {
            Files.createDirectory(dir);
            for (var file : sample.entrySet()) {
                Path destination = dir.resolve(file.getKey());
                Files.createDirectories(destination.getParent());
                Files.writeString(destination, file.getValue());
            }
        }
        check(PracticeCleanup.scan(root).size() == 2, "new and legacy cleanup coexist");
        for (var candidate : PracticeCleanup.scan(root)) PracticeCleanup.delete(root, candidate);
        Files.delete(legacy);
        check(PracticePackages.source("package old.name;\npublic class A {}", "com.example.test")
                .startsWith("package com.example.test;"), "replace existing AI package");
        try {
            PracticePackages.packageName("", "exercise-invalid");
            throw new AssertionError("invalid package accepted");
        } catch (IllegalArgumentException expected) { }
        Files.delete(practice);
        for (Path dir = root; dir != null && dir.startsWith(project); dir = dir.getParent()) Files.delete(dir);
        var packages = PracticeFiles.generate(catalog.entries().stream().filter(e -> e.id().equals("go-packages")).findFirst().orElseThrow(), "基础");
        check(packages.containsKey("store/acceptance_test.go"), "go-packages store test");
        check(packages.get("store/acceptance_test.go").contains("example.com/practice/store"), "go-packages store import");
        check(packages.get("run_acceptance.py").contains("store/acceptance_test.go"), "go-packages runner copies store test");
        check(packages.get("run_acceptance.py").contains("'./...'"), "go-packages runs all packages");
        var functions = PracticeFiles.generate(catalog.entries().stream().filter(e -> e.id().equals("c-functions-basic")).findFirst().orElseThrow(), "基础");
        check(functions.containsKey("parser.h"), "c-functions-basic header asset");
        check(functions.get("parser.h").contains("int parse_int(const char *text,int *out);"), "c-functions header declaration");
        check(functions.get("run_acceptance.py").contains("copy('parser.h'"), "c-functions runner provides header");
        System.out.println("PASS: 95 catalogs, generated assets/contracts, unique Java names, cleanup with unknown-file protection");
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
