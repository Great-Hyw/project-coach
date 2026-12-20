package cn.projectcoach;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JOptionPane;

/** Runs only after explicit confirmation, using the current on-disk exercise. */
public final class AcceptanceAction {
    private AcceptanceAction() {}

    public static void clearReport(Project project) {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        VirtualFile selected = editor == null ? null : FileDocumentManager.getInstance().getFile(editor.getDocument());
        try {
            if (selected == null || !selected.isInLocalFileSystem()) throw new IllegalArgumentException("请打开本题源码或验收报告。");
            var target = AcceptanceTarget.find(Path.of(selected.getPath()));
            Path report = target.directory().resolve(AcceptanceReport.FILE);
            if (!Files.exists(report, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                Messages.showInfoMessage(project, "本题没有已保存的验收报告。", "清除本题报告");
                return;
            }
            if (!Files.isRegularFile(report, java.nio.file.LinkOption.NOFOLLOW_LINKS)) throw new IllegalArgumentException("拒绝删除非普通报告文件。");
            VirtualFile result = com.intellij.openapi.vfs.LocalFileSystem.getInstance().refreshAndFindFileByNioFile(report);
            if (result == null) throw new IllegalArgumentException("无法读取本题报告文件。");
            var document = FileDocumentManager.getInstance().getCachedDocument(result);
            if (document != null && FileDocumentManager.getInstance().isDocumentUnsaved(document)) throw new IllegalArgumentException("报告有未保存修改，请先保存或撤销。");
            if (Messages.showYesNoDialog(project, "只删除本题验收报告，不删除源码或作答：\n" + report, "清除本题报告", Messages.getQuestionIcon()) != Messages.YES) return;
            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project, () -> {
                try { result.delete(AcceptanceAction.class); }
                catch (java.io.IOException error) { Messages.showErrorDialog(project, error.getMessage(), "报告删除失败"); }
            });
        } catch (Exception error) { Messages.showErrorDialog(project, error.getMessage(), "清除本题报告"); }
    }

    public static void start(Project project, Component parent) {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        VirtualFile file = editor == null ? null : FileDocumentManager.getInstance().getFile(editor.getDocument());
        /* Current file determines the exercise, not the currently selected catalog entry. */
        AcceptanceTarget.Target target;
        try {
            if (file == null || !file.isInLocalFileSystem()) throw new IllegalArgumentException("请打开本题本地源码文件。");
            target = AcceptanceTarget.find(Path.of(file.getPath()));
        } catch (Exception error) {
            Messages.showErrorDialog(project, error.getMessage(), "无法定位本题验收");
            return;
        }
        startTarget(project, parent, file, target);
    }

    private static void startTarget(Project project, Component parent, VirtualFile file, AcceptanceTarget.Target target) {
        boolean nativeJava = target.stack().equals("Java") || target.stack().equals("Spring");
        Path jdk;
        AcceptancePlan.Plan plan;
        Integer release;
        try {
            plan = AcceptancePlan.discover(target, project.getBasePath() == null ? null : Path.of(project.getBasePath()));
            jdk = nativeJava ? javaHome(project, file) : null;
            release = nativeJava ? AcceptancePlan.javaRelease(plan) : null;
        } catch (Exception error) {
            Messages.showErrorDialog(project, error.getMessage(), "独立断言验收");
            return;
        }
        if (JOptionPane.showConfirmDialog(parent,
                "将保存并验收本题当前实现，不使用参考答案。\n这不是沙箱，代码有当前用户权限；Spring/Vue 可能下载依赖。\n最长运行300秒。\n\n题目：" + target.id() + "\n项目：" + plan.projectRoot() + "\n方式：" + plan.method() + "\n目录：" + target.directory() + "\n报告：" + target.directory().resolve(AcceptanceReport.FILE) + "\n\n确认执行？",
                "执行独立验收确认", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        /* 保存文档属于模型写操作，需要 write-intent 锁；按钮回调运行在 EDT 上，裸调会抛线程断言异常。 */
        com.intellij.openapi.application.WriteIntentReadAction.run(
                () -> FileDocumentManager.getInstance().saveAllDocuments());
        final Path path = target.directory();
        new Task.Backgroundable(project, "运行本题独立断言验收", false) {
            @Override public void run(ProgressIndicator indicator) {
                String report;
                long start = System.nanoTime();
                try {
                    report = nativeJava ? NativeAcceptance.run(path, target.stack(), target.source(), jdk, release)
                            : LanguageAcceptance.run(path, target.stack(), target.source(), target.id(), plan.projectRoot());
                } catch (Exception error) {
                    report = "# 独立验收未完成\n\n状态：未通过/未完成。\n错误类型：" + error.getClass().getSimpleName()
                            + "\n原因：" + error.getMessage() + "\n请检查工具链、依赖、当前源码及测试日志，不得视为验收通过。\n";
                }
                String text = AcceptanceReport.format(target, plan, report, (System.nanoTime() - start) / 1000000);
                try { AcceptanceReport.save(path, text); }
                catch (Exception error) {
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) Messages.showErrorDialog(project, "验收报告保存失败：" + error.getMessage(), "本题验收报告");
                    });
                    return;
                }
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!project.isDisposed()) {
                        VirtualFile result = com.intellij.openapi.vfs.LocalFileSystem.getInstance().refreshAndFindFileByNioFile(path.resolve(AcceptanceReport.FILE));
                        if (result != null) Editors.open(project, result);
                    }
                });
            }
        }.queue();
    }

    private static Path javaHome(Project project, VirtualFile file) {
        var module = com.intellij.openapi.module.ModuleUtilCore.findModuleForFile(file, project);
        var sdk = module == null ? null : com.intellij.openapi.roots.ModuleRootManager.getInstance(module).getSdk();
        if (sdk == null) sdk = com.intellij.openapi.roots.ProjectRootManager.getInstance(project).getProjectSdk();
        String home = sdk == null ? System.getenv("JAVA_HOME") : sdk.getHomePath();
        if (home == null) home = System.getProperty("java.home");
        Path root = Path.of(home);
        String suffix = System.getProperty("os.name").startsWith("Windows") ? ".exe" : "";
        if (!Files.isRegularFile(root.resolve("bin/javac" + suffix)) || !Files.isRegularFile(root.resolve("bin/java" + suffix))) {
            throw new IllegalArgumentException("未找到完整 JDK，请为当前模块或项目配置 JDK（Java/Spring 不需要 Python）。");
        }
        return root;
    }
}
