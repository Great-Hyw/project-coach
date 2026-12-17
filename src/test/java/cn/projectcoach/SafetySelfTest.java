package cn.projectcoach;

import com.google.gson.Gson;
import java.nio.file.*;
import java.util.*;

public final class SafetySelfTest {
    public static void main(String[] args) throws Exception {
        var input = new LinkedHashMap<String,Object>();
        input.put("title", "练习"); input.put("task", "实现计数器");
        input.put("checks", List.of("返回值", "边界", "异常")); input.put("file", "Practice.java");
        input.put("starter", "class Practice { // TODO\n}"); input.put("answer", "class Practice { int count; }");
        input.put("explanation", "构造独立状态");
        var gson = new Gson();
        if (!AiExercise.parse(gson.toJson(input), "Java").file().equals("Practice.java")) throw new AssertionError();
        input.put("file", "../Practice.java");
        try { AiExercise.parse(gson.toJson(input), "Java"); throw new AssertionError("path traversal accepted"); }
        catch (IllegalArgumentException expected) {}
        try { AiClient.ask("http://example.test", "m", "k", "x"); throw new AssertionError("HTTP accepted"); }
        catch (IllegalArgumentException expected) {}
        Path dir = Files.createTempDirectory("coach-runner-selftest-");
        Path java = Path.of(System.getProperty("java.home"),"bin","java.exe");
        var result = TestRunner.run(List.of(java.toString(),"-version"), dir, 5);
        if (result.exitCode()!=0 || result.timedOut()) throw new AssertionError(result.report());
        Files.writeString(dir.resolve("Wait.java"), "class Wait { public static void main(String[] a)throws Exception {Thread.sleep(60000);} }");
        var timeout = TestRunner.run(List.of(java.toString(), dir.resolve("Wait.java").toString()), dir, 1);
        if (!timeout.timedOut() || timeout.exitCode()!=-1) throw new AssertionError("timeout failed");
        Files.delete(dir.resolve("Wait.java")); Files.delete(dir);
        System.out.println("PASS: AI shape/path/HTTPS rejection and actual process success/timeout");
    }
}
