/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class TestRunner {
    private TestRunner() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Result run(List<String> list, Path path, int n) throws Exception {
        String string;
        boolean bl;
        if (list.isEmpty() || !Path.of(list.get(0), new String[0]).isAbsolute() || !Files.isRegularFile(Path.of(list.get(0), new String[0]), new LinkOption[0])) {
            throw new IllegalArgumentException("\u8bf7\u9009\u62e9\u5b58\u5728\u7684\u7edd\u5bf9\u8def\u5f84\u53ef\u6267\u884c\u6587\u4ef6\u3002");
        }
        String string2 = list.get(0).toLowerCase(Locale.ROOT);
        if (string2.endsWith(".bat") || string2.endsWith(".cmd")) {
            throw new IllegalArgumentException("\u4e0d\u76f4\u63a5\u8fd0\u884c bat/cmd\uff1b\u8bf7\u4f7f\u7528 java.exe\u3001node.exe \u6216\u5176\u4ed6\u771f\u5b9e\u53ef\u6267\u884c\u6587\u4ef6\u3002");
        }
        if (!Files.isDirectory(path, new LinkOption[0]) || n < 1 || n > 300) {
            throw new IllegalArgumentException("\u76ee\u5f55\u6216\u8d85\u65f6\u65e0\u6548\u3002");
        }
        Process process = new ProcessBuilder(list).directory(path.toFile()).redirectErrorStream(true).start();
        process.getOutputStream().close();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Thread thread = Thread.ofPlatform().daemon().start(() -> {
            try (InputStream inputStream = process.getInputStream();){
                int bytesRead;
                byte[] byArray = new byte[4096];
                while ((bytesRead = inputStream.read(byArray)) != -1) {
                    ByteArrayOutputStream byteArrayOutputStream2 = byteArrayOutputStream;
                    synchronized (byteArrayOutputStream2) {
                        int n2 = Math.min(bytesRead, 65536 - byteArrayOutputStream.size());
                        if (n2 > 0) {
                            byteArrayOutputStream.write(byArray, 0, n2);
                        }
                    }
                }
                return;
            }
            catch (IOException iOException) {
                // empty catch block
            }
        });
        try {
            bl = process.waitFor(n, TimeUnit.SECONDS);
        }
        catch (InterruptedException interruptedException) {
            TestRunner.stop(process);
            throw interruptedException;
        }
        if (!bl) {
            TestRunner.stop(process);
        }
        thread.join(2000L);
        ByteArrayOutputStream byteArrayOutputStream2 = byteArrayOutputStream;
        synchronized (byteArrayOutputStream2) {
            string = byteArrayOutputStream.toString(StandardCharsets.UTF_8);
        }
        return new Result(bl ? process.exitValue() : -1, !bl, string);
    }

    private static void stop(Process process) {
        process.descendants().forEach(processHandle -> {
            try {
                processHandle.destroyForcibly();
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        });
        process.destroyForcibly();
    }

    public record Result(int exitCode, boolean timedOut, String output) {
        public String report() {
            return "# \u6d4b\u8bd5\u8fdb\u7a0b\u6267\u884c\u8bc1\u636e\n\n\u8d85\u65f6\uff1a" + this.timedOut + "\n\u9000\u51fa\u7801\uff1a" + this.exitCode + "\n\u7ed3\u8bba\uff1a" + (this.timedOut ? "\u6267\u884c\u8d85\u65f6" : (this.exitCode == 0 ? "\u8fdb\u7a0b\u6210\u529f\u9000\u51fa\uff1b\u4e0d\u4ee3\u8868\u6bcf\u6761\u4e1a\u52a1\u9a8c\u6536\u9879\u901a\u8fc7" : "\u8fdb\u7a0b\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u65e5\u5fd7")) + "\n\n## \u5408\u5e76\u8f93\u51fa\uff08UTF-8\uff0c\u6700\u591a\u4fdd\u7559 64 KiB\uff09\n" + this.output + "\n\n\u4ecd\u9700\u6838\u5bf9\u5b9e\u9645\u6267\u884c\u6d4b\u8bd5\u6570\u91cf\u3001\u8df3\u8fc7\u9879\u53ca\u65ad\u8a00\u662f\u5426\u8986\u76d6\u672c\u9898\u3002\u6784\u5efa\u6210\u529f\u4e0d\u7b49\u4e8e\u4e1a\u52a1\u6b63\u786e\u3002\n";
        }
    }
}
