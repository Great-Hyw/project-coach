package cn.projectcoach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.regex.Pattern;

/** Read metadata, never execute the Python runner to discover a Java exercise. */
final class AcceptanceTarget {
    record Target(Path directory, String stack, String source, String id) {}
    private AcceptanceTarget() {}

    static Target find(Path selectedFile) throws IOException {
        for (Path dir = selectedFile.toAbsolutePath().getParent(); dir != null; dir = dir.getParent()) {
            Path marker = dir.resolve(PracticeCleanup.MARKER);
            Path runner = dir.resolve("run_acceptance.py");
            if (!Files.isRegularFile(marker, LinkOption.NOFOLLOW_LINKS)) continue;
            if (!Files.readString(marker).trim().equals(PracticeCleanup.SIGNATURE)) continue;
            if (!Files.isRegularFile(runner, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("本题没有独立验收资产；AI 题不能冒充已有断言验收。");
            }
            if (Files.size(runner) > 262144) throw new IOException("验收元数据过大。");
            String text = Files.readString(runner);
            String stack = field(text, "STACK"), source = field(text, "SOURCE"), id = field(text, "ID");
            if (!source.matches("[A-Za-z_][A-Za-z0-9_]*\\.[A-Za-z]+") || !id.matches("[a-z0-9-]+")) {
                throw new IOException("验收元数据包含非法文件名或题目 ID。");
            }
            if (!Files.isRegularFile(dir.resolve(source), LinkOption.NOFOLLOW_LINKS)) throw new IOException("本题源码不存在：" + source);
            return new Target(dir, stack, source, id);
        }
        throw new IOException("请打开插件生成练习中的源码文件，无法从当前文件确定所属题目。");
    }

    private static String field(String text, String name) throws IOException {
        var matcher = Pattern.compile("(?m)^" + name + "=['\"]([A-Za-z0-9_.-]+)['\"]\\r?$").matcher(text);
        if (!matcher.find()) throw new IOException("缺少本题验收元数据：" + name);
        return matcher.group(1);
    }
}
