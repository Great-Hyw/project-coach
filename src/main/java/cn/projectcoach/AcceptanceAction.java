package cn.projectcoach;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileTypes.PlainTextFileType;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testFramework.LightVirtualFile;
import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;

/** Runs only after explicit confirmation, using the current on-disk exercise. */
public final class AcceptanceAction {
    private AcceptanceAction() {}

    public static void start(Project project, Component parent) {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        VirtualFile file = editor == null ? null : FileDocumentManager.getInstance().getFile(editor.getDocument());
        VirtualFile directory = file == null ? null : file.getParent();
        Path workingDirectory = null;
        for (int depth = 0; depth < 3 && directory != null; depth++, directory = directory.getParent()) {
            VirtualFile runner = directory.findChild("run_acceptance.py");
            VirtualFile marker = directory.findChild(PracticeCleanup.MARKER);
            if (directory.isInLocalFileSystem() && runner != null && !runner.isDirectory()
                    && marker != null && !marker.isDirectory()) {
                workingDirectory = Path.of(directory.getPath());
                break;
            }
        }
        if (workingDirectory == null) {
            Messages.showInfoMessage(project, "请打开已生成练习中的源码文件；本目录或上两级必须同时有 run_acceptance.py 和插件生成标记。AI题或旧题可能没有独立验收资产。", "独立断言验收");
            return;
        }
        String input = JOptionPane.showInputDialog(parent, "Python 3.11+ 可执行文件绝对路径（不保存；不加引号；不支持 bat/cmd）：", "运行本题独立验收", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        String python = input.trim();
        try {
            Path executable = Path.of(python);
            String lower = python.toLowerCase(Locale.ROOT);
            if (!executable.isAbsolute() || !Files.isRegularFile(executable)
                    || lower.endsWith(".bat") || lower.endsWith(".cmd")) {
                throw new IllegalArgumentException("请选择存在的 Python 可执行文件绝对路径，不支持 bat/cmd。");
            }
        } catch (IllegalArgumentException error) {
            Messages.showErrorDialog(project, error.getMessage(), "独立断言验收");
            return;
        }
        if (JOptionPane.showConfirmDialog(parent,
                "将保存所有打开的文档，并运行本题当前代码与 run_acceptance.py。\n这不是沙箱：程序有你的用户权限，可读写文件和访问网络。\nSpring/Vue 测试可能下载依赖；仅运行你信任的练习和验收脚本。\n最长运行300秒；成功也不代表完整生产验收。\n\nPython：" + python + "\n练习目录：" + workingDirectory + "\n\n确认保存并执行？",
                "执行独立验收确认", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        FileDocumentManager.getInstance().saveAllDocuments();
        final Path path = workingDirectory;
        new Task.Backgroundable(project, "运行本题独立断言验收", false) {
            @Override public void run(ProgressIndicator indicator) {
                String report;
                try {
                    report = TestRunner.run(List.of(python, "run_acceptance.py"), path, 300).report();
                } catch (Exception error) {
                    report = "# 独立验收未完成\n\n状态：未通过/未完成。\n错误类型：" + error.getClass().getSimpleName()
                            + "\n请检查 Python 路径、依赖、当前源码及测试日志，不得视为验收通过。\n";
                }
                String text = report + "\n\n## 验收范围\n仅针对本题当前代码与随题断言；必须核对执行数量、跳过项和依赖错误。\n不代表完整生产验收、安全证明或真实外部服务集成通过。\n目录：" + path;
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!project.isDisposed()) {
                        FileEditorManager.getInstance(project).openFile(
                                new LightVirtualFile("独立验收报告.md", PlainTextFileType.INSTANCE, text), true);
                    }
                });
            }
        }.queue();
    }
}
