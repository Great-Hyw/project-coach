package cn.projectcoach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.OffsetDateTime;

final class AcceptanceReport {
    static final String FILE = "ACCEPTANCE-REPORT.md";
    private AcceptanceReport() {}

    static String format(AcceptanceTarget.Target target, AcceptancePlan.Plan plan, String evidence, long millis) {
        boolean pass = evidence.contains("\nPASS：") && !evidence.contains("NOT PASSED");
        return "# " + (pass ? "✅ 验收通过" : "❌ 验收未通过 / 未完成") + "\n\n## 1. 结论\n\n- 状态：**" + (pass ? "通过现有断言" : "未通过 / 未完成")
                + "**\n- 时间：" + OffsetDateTime.now() + "\n- 总耗时：" + millis + " ms\n- 题目：`" + target.id()
                + "`\n- 源码：`" + target.directory().resolve(target.source()) + "`\n\n## 2. 项目与验收方式\n\n- 方向：" + plan.stack()
                + "\n- 项目目录：`" + plan.projectRoot() + "`\n- 识别的构建配置：" + (plan.configuration() == null ? "未发现，使用本题独立测试资产" : "`" + plan.configuration() + "`")
                + "\n- 验收方式：" + plan.method() + "\n- 范围：当前题目当前实现与随题断言；不执行其他题目，不复制参考答案。\n"
                + "\n<details>\n<summary>展开执行明细与原始日志</summary>\n\n" + evidence
                + "\n\n</details>\n\n## 4. 结果边界\n\n构建成功不等于业务正确。通过仅代表现有测试覆盖的情况，不代表所有需求、真实外部服务集成或生产安全证明。\n"
                + "本报告每次验收更新，不累积副本；清理该练习时可一并删除。\n";
    }

    static Path save(Path exercise, String text) throws IOException {
        Path report = exercise.resolve(FILE);
        if (Files.exists(report, LinkOption.NOFOLLOW_LINKS) && !Files.isRegularFile(report, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("拒绝覆盖非普通报告文件：" + report);
        }
        Path temp = Files.createTempFile(exercise, ".acceptance-report-", ".tmp");
        try {
            Files.writeString(temp, text);
            try { Files.move(temp, report, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (java.nio.file.AtomicMoveNotSupportedException unsupported) { Files.move(temp, report, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
        return report;
    }
}
