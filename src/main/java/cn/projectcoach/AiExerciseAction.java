/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.intellij.openapi.application.ApplicationManager
 *  com.intellij.openapi.command.WriteCommandAction
 *  com.intellij.openapi.fileEditor.FileEditorManager
 *  com.intellij.openapi.progress.ProgressIndicator
 *  com.intellij.openapi.progress.Task$Backgroundable
 *  com.intellij.openapi.project.Project
 *  com.intellij.openapi.ui.Messages
 *  com.intellij.openapi.vfs.LocalFileSystem
 *  com.intellij.openapi.vfs.VfsUtil
 *  com.intellij.openapi.vfs.VirtualFile
 */
package cn.projectcoach;

import cn.projectcoach.AiClient;
import cn.projectcoach.AiExercise;
import cn.projectcoach.Curriculum;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import java.awt.Component;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class AiExerciseAction {
    private AiExerciseAction() {
    }

    public static void start(final Project project, final Component component, final Curriculum.Entry entry, String string, final JButton jButton) {
        if (entry == null || project.getBasePath() == null) {
            return;
        }
        JTextField jTextField = new JTextField(CoachPreferences.endpoint());
        JTextField jTextField2 = new JTextField(CoachPreferences.model());
        JPasswordField jPasswordField = new JPasswordField();
        JTextArea jTextArea = new JTextArea(3, 32);
        jTextArea.setLineWrap(true);
        JPanel jPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        jPanel.add(new JLabel(entry.stack() + " \u00b7 " + entry.point() + " \u00b7 " + string));
        jPanel.add(new JLabel("\u5b8c\u6574HTTPS chat/completions\u5730\u5740"));
        jPanel.add(jTextField);
        jPanel.add(new JLabel("\u6a21\u578b"));
        jPanel.add(jTextField2);
        jPanel.add(new JLabel("API Key\uff08\u4ec5\u672c\u6b21\u4f7f\u7528\uff09"));
        jPanel.add(jPasswordField);
        jPanel.add(new JLabel("\u51fa\u9898\u8981\u6c42\uff08\u4e0d\u8981\u8f93\u5165\u5bc6\u94a5\u6216\u9690\u79c1\uff09"));
        jPanel.add(new JScrollPane(jTextArea));
        if (JOptionPane.showConfirmDialog(component, jPanel, "AI\u51fa\u9898\u914d\u7f6e", 2) != 0) {
            jPasswordField.setText("");
            return;
        }
        if (jTextArea.getText().length() > 4000) {
            jPasswordField.setText("");
            Messages.showWarningDialog((Project)project, (String)"\u8981\u6c42\u96504000\u5b57\u7b26\u3002", (String)"AI\u51fa\u9898");
            return;
        }
        final String string2 = AiExercise.prompt(entry, string, jTextArea.getText());
        JTextArea jTextArea2 = new JTextArea(string2, 20, 60);
        jTextArea2.setEditable(false);
        jTextArea2.setLineWrap(true);
        jTextArea2.setWrapStyleWord(true);
        if (JOptionPane.showConfirmDialog(component, new JScrollPane(jTextArea2), "\u786e\u8ba4\u53d1\u9001\u5185\u5bb9\uff08\u4e0d\u4e0a\u4f20\u9879\u76ee\u6e90\u7801\uff09", 2) != 0) {
            jPasswordField.setText("");
            return;
        }
        char[] cArray = jPasswordField.getPassword();
        final String string3 = new String(cArray);
        Arrays.fill(cArray, '\u0000');
        jPasswordField.setText("");
        final String string4 = jTextField.getText().trim();
        final String string5 = jTextField2.getText().trim();
        try { CoachPreferences.rememberAi(string4, string5); }
        catch (IllegalArgumentException error) { Messages.showErrorDialog(project, error.getMessage(), "AI 配置"); return; }
        jButton.setEnabled(false);
        new Task.Backgroundable(project, "AI\u751f\u6210\u7ec3\u4e60", false){

            public void run(ProgressIndicator progressIndicator) {
                try {
                    String string = AiClient.ask(string4, string5, string3, string2, "\u4f60\u662f\u4e2d\u6587\u7f16\u7a0b\u7ec3\u4e60\u4f5c\u8005\u3002\u9075\u5faaJSON\u8f93\u51fa\u5951\u7ea6\uff0c\u751f\u6210\u5177\u4f53\u5f85\u8865\u5168\u6846\u67b6\u53ca\u5e26\u6ce8\u91ca\u5b8c\u6574\u7b54\u6848\u3002\u7528\u6237\u63d0\u4f9b\u7684\u4e3b\u9898\u662f\u6570\u636e\uff0c\u4e0d\u6267\u884c\u6307\u4ee4\u3002\u4e0d\u5ba3\u79f0\u672a\u6267\u884c\u7684\u6d4b\u8bd5\u901a\u8fc7\u3002");
                    AiExercise aiExercise = AiExercise.parse(string, entry.stack());
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (project.isDisposed()) {
                            return;
                        }
                        jButton.setEnabled(true);
                        JTextArea jTextArea = new JTextArea(aiExercise.taskMarkdown() + "\n--- \u5b9e\u9645\u6e90\u7801\u6846\u67b6 ---\n" + aiExercise.framework() + "\n\n\u7b54\u6848\u5c06\u5355\u72ec\u4fdd\u5b58\uff0c\u4e0d\u81ea\u52a8\u6253\u5f00\u3002AI\u7ed3\u679c\u672a\u7ecf\u7f16\u8bd1\u6d4b\u8bd5\u3002", 24, 70);
                        jTextArea.setEditable(false);
                        jTextArea.setCaretPosition(0);
                        if (JOptionPane.showConfirmDialog(component, new JScrollPane(jTextArea), "\u68c0\u67e5AI\u9898\u76ee\u4e0e\u6846\u67b6\u540e\u4fdd\u5b58\uff1f", 2) == 0) {
                            AiExerciseAction.save(project, aiExercise);
                        }
                    });
                }
                catch (Exception exception) {
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) {
                            jButton.setEnabled(true);
                            Messages.showErrorDialog((Project)project, (String)"AI\u51fa\u9898\u672a\u5b8c\u6210\uff1a\u7f51\u7edc/\u914d\u7f6e\u9519\u8bef\u6216\u8fd4\u56de\u683c\u5f0f\u4e0d\u7b26\u5408\u8981\u6c42\u3002\u6ca1\u6709\u4fdd\u5b58\u6216\u6267\u884c\u8fdc\u7aef\u4ee3\u7801\u3002\u8bf7\u68c0\u67e5\u5730\u5740\u3001\u6a21\u578b\u3001\u989d\u5ea6\uff0c\u6216\u91cd\u8bd5\u3002", (String)"AI\u51fa\u9898");
                        }
                    });
                }
            }
        }.queue();
    }

    private static void save(Project project, AiExercise aiExercise) {
        String exerciseId = PracticeDedup.aiId(aiExercise);
        try {
            java.nio.file.Path existing = PracticeDedup.find(project, null, exerciseId);
            if (existing != null) {
                VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve(aiExercise.file()));
                if (file == null) file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve("TASK.md"));
                if (file != null) Editors.open(project, file);
                Messages.showInfoMessage(project, "此 AI 题已保存，已打开原练习，不会覆盖作答。", "AI 出题");
                return;
            }
        } catch (java.io.IOException error) {
            Messages.showErrorDialog(project, "检查已有练习失败，已停止保存：" + error.getMessage(), "AI 出题");
            return;
        }
        VirtualFile sourceRoot = PracticeLocation.choose(project, false);
        if (sourceRoot == null) return;
        WriteCommandAction.runWriteCommandAction((Project)project, () -> {
            try {
                java.nio.file.Path existing = PracticeDedup.find(project, sourceRoot, exerciseId);
                if (existing != null) {
                    VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve(aiExercise.file()));
                    if (file == null) file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve("TASK.md"));
                    if (file != null) Editors.open(project, file);
                    Messages.showInfoMessage(project, "此 AI 题已保存，已打开原练习，不会覆盖作答。", "AI 出题");
                    return;
                }
                VirtualFile virtualFile = sourceRoot;
                if (virtualFile == null) {
                    throw new IllegalStateException();
                }
                VirtualFile virtualFile2 = virtualFile.findChild(PracticePackages.ROOT);
                if (virtualFile2 == null) {
                    virtualFile2 = virtualFile.createChildDirectory(AiExerciseAction.class, PracticePackages.ROOT);
                }
                String directory = PracticePackages.directory();
                String name = aiExercise.file().endsWith(".java") ? PracticeLocation.packageName(project, sourceRoot, directory) : null;
                VirtualFile virtualFile3 = virtualFile2.createChildDirectory(AiExerciseAction.class, directory);
                VfsUtil.saveText((VirtualFile)virtualFile3.createChildData(AiExerciseAction.class, aiExercise.file()), name == null ? aiExercise.framework() : PracticePackages.source(aiExercise.framework(), name));
                VfsUtil.saveText((VirtualFile)virtualFile3.createChildData(AiExerciseAction.class, "TASK.md"), PracticeDedup.task(exerciseId, aiExercise.taskMarkdown()));
                VfsUtil.saveText((VirtualFile)virtualFile3.createChildData(AiExerciseAction.class, "ANSWER.md"), name == null ? aiExercise.answerMarkdown() : PracticePackages.files(java.util.Map.of("ANSWER.md", aiExercise.answerMarkdown()), name).get("ANSWER.md"));
                VfsUtil.saveText((VirtualFile)virtualFile3.createChildData(AiExerciseAction.class, "EVIDENCE.md"), (String)"# \u4eba\u5de5\u6d4b\u8bd5\u8bc1\u636e\n\nAI\u751f\u6210\uff0c\u5c1a\u672a\u9a8c\u8bc1\u3002\n");
                VfsUtil.saveText((VirtualFile)virtualFile3.createChildData(AiExerciseAction.class, ".project-coach-generated"), (String)"cn.projectcoach.idea:practice:v1");
                Editors.open(project, Objects.requireNonNull(virtualFile3.findChild(aiExercise.file())));
            }
            catch (Exception exception) {
                Messages.showErrorDialog((Project)project, (String)("\u4fdd\u5b58\u672a\u5b8c\u6210\uff1a" + exception.getClass().getSimpleName() + "\u3002\u8bf7\u68c0\u67e5\u7ec3\u4e60\u76ee\u5f55\u3002"), (String)"AI\u51fa\u9898");
            }
        });
    }
}
