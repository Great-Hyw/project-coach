/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.intellij.openapi.application.ApplicationManager
 *  com.intellij.openapi.command.WriteCommandAction
 *  com.intellij.openapi.editor.Editor
 *  com.intellij.openapi.fileEditor.FileDocumentManager
 *  com.intellij.openapi.fileEditor.FileEditorManager
 *  com.intellij.openapi.fileTypes.FileType
 *  com.intellij.openapi.fileTypes.PlainTextFileType
 *  com.intellij.openapi.progress.ProgressIndicator
 *  com.intellij.openapi.progress.Task$Backgroundable
 *  com.intellij.openapi.project.Project
 *  com.intellij.openapi.ui.Messages
 *  com.intellij.openapi.vfs.LocalFileSystem
 *  com.intellij.openapi.vfs.VfsUtil
 *  com.intellij.openapi.vfs.VirtualFile
 *  com.intellij.openapi.wm.ToolWindow
 *  com.intellij.openapi.wm.ToolWindowFactory
 *  com.intellij.testFramework.LightVirtualFile
 *  com.intellij.ui.content.ContentFactory
 */
package cn.projectcoach;

import cn.projectcoach.AiClient;
import cn.projectcoach.AiExerciseAction;
import cn.projectcoach.CoachLayout;
import cn.projectcoach.Curriculum;
import cn.projectcoach.EnvironmentDetector;
import cn.projectcoach.ExerciseMaterial;
import cn.projectcoach.MaterialFiles;
import cn.projectcoach.PracticeCleanup;
import cn.projectcoach.PracticeFiles;
import cn.projectcoach.Review;
import cn.projectcoach.TestRunner;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.PlainTextFileType;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.testFramework.LightVirtualFile;
import com.intellij.ui.content.ContentFactory;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class CoachToolWindowFactory
implements ToolWindowFactory {
    public void createToolWindowContent(final Project project, ToolWindow toolWindow) {
        JPanel jPanel = new JPanel(new BorderLayout(8, 8));
        JPanel selectorPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        Curriculum curriculum = Curriculum.builtin();
        final JComboBox jComboBox = new JComboBox();
        final JButton jButton = new JButton("\u91cd\u65b0\u68c0\u6d4b\u73af\u5883 / \u67e5\u770b\u4f9d\u636e");
        JComboBox jComboBox2 = new JComboBox();
        JComboBox jComboBox3 = new JComboBox();
        JComboBox jComboBox4 = new JComboBox();
        JComboBox<String> jComboBox5 = new JComboBox<String>(new String[]{"\u57fa\u7840", "\u8fdb\u9636", "\u6311\u6218"});
        jComboBox5.setSelectedItem(CoachPreferences.get("difficulty", "基础"));
        final JTextArea jTextArea = new JTextArea();
        jTextArea.setEditable(false);
        jTextArea.setLineWrap(true);
        jTextArea.setWrapStyleWord(true);
        JButton jButton2 = new JButton("\u751f\u6210\u672c\u5730\u7ec3\u4e60\u6587\u4ef6");
        JButton jButton3 = new JButton("\u67e5\u770b\u6240\u9009\u9898\u53c2\u8003\u7b54\u6848\u2026");
        JButton jButton4 = new JButton("AI \u51fa\u65b0\u9898\u2026");
        JButton acceptanceButton = new JButton("运行本题独立断言验收…");
        acceptanceButton.addActionListener(event -> AcceptanceAction.start(project, jPanel));
        javax.swing.JPopupMenu reportMenu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem clearReport = new javax.swing.JMenuItem("清除本题验收报告…");
        clearReport.addActionListener(event -> AcceptanceAction.clearReport(project));
        reportMenu.add(clearReport);
        acceptanceButton.setComponentPopupMenu(reportMenu);
        acceptanceButton.setToolTipText("验收结果保存在题目目录；右键可清除本题报告");
        jButton4.addActionListener(actionEvent -> AiExerciseAction.start(project, jPanel, (Curriculum.Entry)jComboBox4.getSelectedItem(), (String)jComboBox5.getSelectedItem(), jButton4));
        JButton jButton5 = new JButton("\u68c0\u67e5\u5f53\u524d\u6e90\u7801\uff08\u4ec5\u7ebf\u7d22\uff09");
        JButton jButton6 = new JButton("\u8bb0\u5f55\u6d4b\u8bd5\u8bc1\u636e / \u9a8c\u6536\u72b6\u6001");
        final JButton jButton7 = new JButton("\u53ef\u9009 AI \u8f85\u52a9\u8bc4\u5ba1\u2026");
        Runnable runnable = () -> {
            Curriculum.Entry entry = (Curriculum.Entry)jComboBox4.getSelectedItem();
            String difficulty = (String)jComboBox5.getSelectedItem();
            if (entry != null) {
                jTextArea.setText(entry.markdown(difficulty));
                jTextArea.setCaretPosition(0);
            } else {
                jTextArea.setText("当前方向在「" + difficulty + "」难度下没有题目。" + ("基础".equals(difficulty) ? "" : "可切换难度，或查看该方向已有的基础题。"));
                jTextArea.setCaretPosition(0);
            }
        };
        boolean[] blArray = new boolean[]{false};
        Runnable runnable2 = () -> {
            jComboBox4.removeAllItems();
            curriculum.find((String)jComboBox.getSelectedItem(), (String)jComboBox2.getSelectedItem(), (String)jComboBox3.getSelectedItem(), (String)jComboBox5.getSelectedItem()).forEach(jComboBox4::addItem);
            runnable.run();
        };
        Runnable runnable3 = () -> {
            jComboBox3.removeAllItems();
            curriculum.points((String)jComboBox.getSelectedItem(), (String)jComboBox2.getSelectedItem(), (String)jComboBox5.getSelectedItem()).forEach(jComboBox3::addItem);
            if (jComboBox3.getItemCount() == 0) {
                jTextArea.setText("该章节在「" + jComboBox5.getSelectedItem() + "」难度下没有知识点。");
                jTextArea.setCaretPosition(0);
            }
        };
        Runnable runnable4 = () -> {
            blArray[0] = true;
            jComboBox2.removeAllItems();
            curriculum.chapters((String)jComboBox.getSelectedItem(), (String)jComboBox5.getSelectedItem()).forEach(jComboBox2::addItem);
            runnable3.run();
            blArray[0] = false;
            runnable2.run();
            if (jComboBox2.getItemCount() == 0) {
                jTextArea.setText("该方向在「" + jComboBox5.getSelectedItem() + "」难度下没有章节。");
                jTextArea.setCaretPosition(0);
            }
        };
        jComboBox.addActionListener(actionEvent -> {
            CoachPreferences.set("stack", (String)jComboBox.getSelectedItem());
            runnable4.run();
        });
        jComboBox2.addActionListener(actionEvent -> {
            if (blArray[0]) {
                return;
            }
            blArray[0] = true;
            runnable3.run();
            blArray[0] = false;
            runnable2.run();
        });
        jComboBox3.addActionListener(actionEvent -> {
            if (!blArray[0]) {
                runnable2.run();
            }
        });
        jComboBox4.addActionListener(actionEvent -> runnable.run());
        jComboBox5.addActionListener(actionEvent -> {
            CoachPreferences.set("difficulty", (String)jComboBox5.getSelectedItem());
            runnable4.run();
        });
        selectorPanel.setBorder(BorderFactory.createTitledBorder("\u9009\u62e9\u7ec3\u4e60"));
        CoachLayout.field(selectorPanel, "\u65b9\u5411", jComboBox);
        CoachLayout.field(selectorPanel, "\u7ae0\u8282", jComboBox2);
        CoachLayout.field(selectorPanel, "\u77e5\u8bc6\u70b9", jComboBox3);
        CoachLayout.field(selectorPanel, "\u9898\u76ee", jComboBox4);
        CoachLayout.field(selectorPanel, "\u96be\u5ea6", jComboBox5);
        Runnable runnable5 = () -> {
            jButton.setEnabled(false);
            new Task.Backgroundable(project, "\u68c0\u6d4b\u5f00\u53d1\u73af\u5883", false){

                public void run(ProgressIndicator progressIndicator) {
                    List<EnvironmentDetector.Detection> list = EnvironmentDetector.detect(project.getBasePath() == null ? null : Path.of(project.getBasePath(), new String[0]));
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (project.isDisposed()) {
                            return;
                        }
                        String string = CoachPreferences.get("stack", "Java");
                        jComboBox.removeAllItems();
                        list.stream().filter(EnvironmentDetector.Detection::available).map(EnvironmentDetector.Detection::stack).forEach(jComboBox::addItem);
                        if (string != null && list.stream().anyMatch(detection -> detection.available() && detection.stack().equals(string))) {
                            jComboBox.setSelectedItem(string);
                        }
                        jButton.setEnabled(true);
                        StringBuilder stringBuilder = new StringBuilder("# \u5f00\u53d1\u73af\u5883\u68c0\u6d4b\uff08\u4ec5\u5b58\u5728\u6027\u68c0\u67e5\uff0c\u4e0d\u8bc1\u660e\u5de5\u5177\u80fd\u8fd0\u884c\uff09\n\n");
                        list.forEach(detection -> stringBuilder.append(detection.available() ? "[\u663e\u793a] " : "[\u672a\u68c0\u6d4b] ").append(detection.stack()).append("\uff1a").append(detection.evidence()).append('\n'));
                        stringBuilder.append("\nC\u3001Vue \u9ed8\u8ba4\u663e\u793a\uff1b\u68c0\u6d4b\u5230 Java \u540c\u65f6\u663e\u793a Spring\uff1bGo\u3001Python \u6309\u73af\u5883\u663e\u793a\u3002\u663e\u793a\u8bfe\u7a0b\u4e0d\u4ee3\u8868\u5de5\u5177\u94fe\u53ef\u8fd0\u884c\u3002\n\u65b0\u589e\u7cfb\u7edf\u73af\u5883\u53d8\u91cf\u540e\u901a\u5e38\u9700\u8981\u91cd\u542f IDEA\uff1b\u4e0d\u81ea\u52a8\u6267\u884c\u4efb\u4f55\u68c0\u6d4b\u7a0b\u5e8f\u3002\n");
                        if (jComboBox.getItemCount() == 0) {
                            stringBuilder.append("\n\u5c1a\u65e0\u53ef\u7528\u65b9\u5411\uff0c\u8bf7\u5b89\u88c5\u5de5\u5177\u94fe\u5e76\u914d\u7f6e\u73af\u5883\u53d8\u91cf\u3002\n");
                        }
                        jTextArea.setText(stringBuilder.toString());
                    });
                }
            }.queue();
        };
        jButton.addActionListener(actionEvent -> runnable5.run());
        runnable5.run();
        final JButton jButton8 = new JButton("\u8fd0\u884c\u6307\u5b9a\u6d4b\u8bd5\u547d\u4ee4\uff08\u9700\u786e\u8ba4\uff09\u2026");
        JButton jButton9 = new JButton("\u6e05\u7406\u63d2\u4ef6\u751f\u6210\u7684\u7ec3\u4e60\u6587\u4ef6\u2026");
        jButton9.addActionListener(actionEvent -> {
            if (project.getBasePath() == null) {
                return;
            }
            try {
                VirtualFile sourceRoot = PracticeLocation.choose(project, true);
                if (sourceRoot == null) return;
                Path path2 = Path.of(sourceRoot.getPath());
                List<PracticeCleanup.Candidate> list = PracticeCleanup.scan(path2);
                if (list.isEmpty()) {
                    Messages.showInfoMessage((Project)project, (String)("\u6ca1\u6709\u53ef\u5b89\u5168\u8bc6\u522b\u7684\u7ec3\u4e60\u76ee\u5f55\u3002\n\u626b\u63cf\u4f4d\u7f6e\uff1a" + path2 + " (project_coach_practice / project-coach-practice)" + "\n" + PracticeCleanup.diagnostics(path2)), (String)"\u6e05\u7406\u7ec3\u4e60");
                    return;
                }
                JList<PracticeCleanup.Candidate> jList = new JList<PracticeCleanup.Candidate>((PracticeCleanup.Candidate[])list.toArray(PracticeCleanup.Candidate[]::new));
                jList.setSelectionMode(2);
                JPanel jPanel2 = new JPanel(new BorderLayout());
                jPanel2.add((Component)new JLabel("\u9009\u62e9\u8981\u6c38\u4e45\u5220\u9664\u7684\u76ee\u5f55\uff08\u542b\u5df2\u4fee\u6539\u7b54\u6848\u4e0e\u8bc1\u636e\uff09\uff1b\u989d\u5916\u6587\u4ef6/\u76ee\u5f55\u4f1a\u8df3\u8fc7"), "North");
                jPanel2.add((Component)new JScrollPane(jList), "Center");
                if (JOptionPane.showConfirmDialog(jPanel, jPanel2, "\u6e05\u7406\u9884\u89c8\uff1a" + path2 + " (project_coach_practice / project-coach-practice)", 2) != 0) {
                    return;
                }
                List<PracticeCleanup.Candidate> list2 = jList.getSelectedValuesList();
                if (list2.isEmpty()) {
                    Messages.showInfoMessage((Project)project, (String)"\u5c1a\u672a\u9009\u4e2d\u8981\u5220\u9664\u7684\u7ec3\u4e60\u3002\u8bf7\u70b9\u51fb\u5217\u8868\u4e2d\u7684\u76ee\u5f55\u4f7f\u5176\u9ad8\u4eae\uff1b\u6309 Ctrl \u53ef\u591a\u9009\u3002\u672a\u5220\u9664\u4efb\u4f55\u6587\u4ef6\u3002", (String)"\u6e05\u7406\u7ec3\u4e60");
                    return;
                }
                String string = String.join((CharSequence)"\n", list2.stream().map(candidate -> candidate.directory().toString()).toList());
                if (Messages.showYesNoDialog((Project)project, (String)("\u5c06\u6c38\u4e45\u5220\u9664\u4ee5\u4e0b\u76ee\u5f55\u4e2d\u7684\u9898\u9762\u3001\u6e90\u7801\uff08\u5305\u62ec\u4f60\u7684\u4fee\u6539\uff09\u548c\u6d4b\u8bd5\u8bb0\u5f55\uff0c\u4e0d\u80fd\u4fdd\u8bc1\u64a4\u9500\u3002\u8bf7\u5148\u5907\u4efd\u3002\n\n" + string), (String)"\u6700\u7ec8\u5220\u9664\u786e\u8ba4", null) != 0) {
                    return;
                }
                int n = 0;
                for (PracticeCleanup.Candidate candidate2 : list2) {
                    boolean bl = candidate2.files().stream().anyMatch(path -> {
                        VirtualFile virtualFile = LocalFileSystem.getInstance().findFileByNioFile(path);
                        return virtualFile != null && FileDocumentManager.getInstance().isFileModified(virtualFile);
                    });
                    if (bl) {
                        throw new IOException("\u5b58\u5728\u672a\u4fdd\u5b58\u7f16\u8f91\uff0c\u8bf7\u5148\u4fdd\u5b58\u6216\u5907\u4efd\u518d\u6e05\u7406\u3002");
                    }
                    PracticeCleanup.delete(path2, candidate2);
                    ++n;
                }
                LocalFileSystem.getInstance().refresh(true);
                jTextArea.setText("\u5df2\u5220\u9664 " + n + " \u4e2a\u7ec3\u4e60\u76ee\u5f55\u3002\u672a\u5220\u9664\u7ec3\u4e60\u6839\u76ee\u5f55\u6216\u5176\u4ed6\u9879\u76ee\u6587\u4ef6\u3002");
            }
            catch (Exception exception) {
                LocalFileSystem.getInstance().refresh(true);
                Messages.showErrorDialog((Project)project, (String)("\u6e05\u7406\u505c\u6b62\uff0c\u90e8\u5206\u76ee\u5f55\u53ef\u80fd\u5df2\u5220\u9664\u3002\u8bf7\u91cd\u65b0\u9884\u89c8\u3002\u539f\u56e0\uff1a" + exception.getMessage()), (String)"\u6e05\u7406\u7ec3\u4e60");
            }
        });
        jButton8.addActionListener(actionEvent -> {
            JTextField jTextField = new JTextField();
            JTextField jTextField2 = new JTextField(project.getBasePath());
            JTextArea jTextArea2 = new JTextArea(6, 40);
            JPanel jPanel2 = new JPanel(new GridLayout(0, 1));
            jPanel2.add(new JLabel("\u53ef\u6267\u884c\u6587\u4ef6\u7edd\u5bf9\u8def\u5f84\uff08\u5982 java.exe / node.exe\uff0c\u4e0d\u652f\u6301 bat/cmd\uff09"));
            jPanel2.add(jTextField);
            jPanel2.add(new JLabel("\u5de5\u4f5c\u76ee\u5f55"));
            jPanel2.add(jTextField2);
            jPanel2.add(new JLabel("\u6bcf\u884c\u4e00\u4e2a\u53c2\u6570\uff1b\u4e0d\u52a0\u5f15\u53f7\uff0c\u4e0d\u7ecf shell\uff1b\u6700\u591a\u8fd0\u884c 120 \u79d2"));
            jPanel2.add(new JScrollPane(jTextArea2));
            if (JOptionPane.showConfirmDialog(jPanel, jPanel2, "\u8fd0\u884c\u81ea\u5df1\u7684\u6d4b\u8bd5\u7a0b\u5e8f", 2) != 0) {
                return;
            }
            final ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add(jTextField.getText().trim());
            jTextArea2.getText().lines().filter(string -> !string.isBlank()).forEach(arrayList::add);
            final String string2 = jTextField2.getText().trim();
            if (Messages.showYesNoDialog((Project)project, (String)("\u8be5\u7a0b\u5e8f\u5c06\u62e5\u6709\u4f60\u7684\u7528\u6237\u6743\u9650\uff0c\u53ef\u8bfb\u5199\u6587\u4ef6\u53ca\u8bbf\u95ee\u7f51\u7edc\u3002\u8fd9\u4e0d\u662f\u6c99\u7bb1\uff0c\u53ea\u8fd0\u884c\u4f60\u4fe1\u4efb\u7684\u9879\u76ee\u3002\n\u76ee\u5f55\uff1a" + string2 + "\n\u53c2\u6570\u5217\u8868\uff1a" + String.valueOf(arrayList) + "\n\u786e\u8ba4\u6267\u884c\uff1f"), (String)"\u6267\u884c\u786e\u8ba4", null) != 0) {
                return;
            }
            jButton8.setEnabled(false);
            new Task.Backgroundable(project, "\u8fd0\u884c\u7528\u6237\u6d4b\u8bd5\u7a0b\u5e8f", false){

                public void run(ProgressIndicator progressIndicator) {
                    String object;
                    try {
                        object = TestRunner.run(arrayList, Path.of(string2, new String[0]), 120).report();
                    }
                    catch (Exception exception) {
                        object = "\u6d4b\u8bd5\u7a0b\u5e8f\u672a\u5b8c\u6210\uff1a" + exception.getClass().getSimpleName() + "\u3002\u8bf7\u68c0\u67e5\u53ef\u6267\u884c\u6587\u4ef6\u3001\u5de5\u4f5c\u76ee\u5f55\u53ca\u53c2\u6570\u3002";
                    }
                    String string = object;
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) {
                            jTextArea.setText(string);
                            jButton8.setEnabled(true);
                        }
                    });
                }
            }.queue();
        });
        jPanel.add((Component)CoachLayout.build(selectorPanel, jTextArea, jButton2, jButton3, jButton5, jButton8, jButton6, jButton, jButton9, jButton7, jButton4, acceptanceButton), "Center");
        JLabel jLabel = new JLabel("  0.9.11-restored · 参数契约与断言资产 · 静态线索 ≠ 验收通过");
        jLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        jPanel.add((Component)jLabel, "South");
        runnable4.run();
        jButton2.addActionListener(actionEvent -> {
            Curriculum.Entry entry = (Curriculum.Entry)jComboBox4.getSelectedItem();
            if (entry == null || project.getBasePath() == null) {
                return;
            }
            String string = (String)jComboBox5.getSelectedItem();
            try {
                Path existing = PracticeDedup.find(project, null, entry.id());
                if (existing != null) {
                    VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve(entry.fileName()));
                    if (file == null) file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve("TASK.md"));
                    if (file != null) Editors.open(project, file);
                    jTextArea.setText("该题已生成，已打开原练习，不新增或覆盖作答：\n" + existing);
                    return;
                }
            } catch (IOException error) {
                Messages.showErrorDialog(project, "检查已有练习失败，已停止生成：" + error.getMessage(), "Project Coach");
                return;
            }
            VirtualFile sourceRoot = PracticeLocation.choose(project, false);
            if (sourceRoot == null) return;
            WriteCommandAction.runWriteCommandAction((Project)project, () -> {
                try {
                    Path existing = PracticeDedup.find(project, sourceRoot, entry.id());
                    if (existing != null) {
                        VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve(entry.fileName()));
                        if (file == null) file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(existing.resolve("TASK.md"));
                        if (file != null) Editors.open(project, file);
                        jTextArea.setText("该题已生成，已打开原练习，不新增或覆盖作答：\n" + existing);
                        return;
                    }
                    VirtualFile virtualFile = sourceRoot;
                    if (virtualFile == null) {
                        throw new IllegalStateException();
                    }
                    VirtualFile virtualFile2 = virtualFile.findChild(PracticePackages.ROOT);
                    if (virtualFile2 == null) {
                        virtualFile2 = virtualFile.createChildDirectory((Object)this, PracticePackages.ROOT);
                    }
                    String directory = PracticePackages.directory();
                    String packageName = entry.fileName().endsWith(".java") ? PracticeLocation.packageName(project, sourceRoot, directory) : null;
                    VirtualFile virtualFile3 = virtualFile2.createChildDirectory((Object)this, directory);
                    Map<String, String> map = PracticeFiles.generate(entry, string);
                    map = new java.util.LinkedHashMap<>(map);
                    map.put("TASK.md", PracticeDedup.task(entry.id(), map.get("TASK.md")));
                    if (packageName != null) map = PracticePackages.files(map, packageName);
                    for (Map.Entry<String, String> entry2 : map.entrySet()) {
                        VirtualFile virtualFile4;
                        int n = entry2.getKey().lastIndexOf(47);
                        VirtualFile virtualFile5 = virtualFile4 = n < 0 ? virtualFile3 : VfsUtil.createDirectoryIfMissing((VirtualFile)virtualFile3, (String)entry2.getKey().substring(0, n));
                        if (virtualFile4 == null) {
                            throw new IOException("\u65e0\u6cd5\u521b\u5efa\u914d\u5957\u76ee\u5f55\uff1a" + entry2.getKey());
                        }
                        VfsUtil.saveText((VirtualFile)virtualFile4.createChildData((Object)this, entry2.getKey().substring(n + 1)), (String)entry2.getValue());
                    }
                    VirtualFile virtualFile6 = virtualFile3.findChild(entry.fileName());
                    if (virtualFile6 != null) {
                        Editors.open(project, virtualFile6);
                    }
                    if (entry.stack().equals("Spring")) {
                        SpringProjectLink.link(project, virtualFile3);
                    }
                    jTextArea.setText("\u5df2\u751f\u6210\u5b9e\u9645\u4ee3\u7801\u6846\u67b6\u5e76\u5728\u4e3b\u7f16\u8f91\u533a\u6253\u5f00\uff1a" + virtualFile3.getPath() + "/" + entry.fileName() + "\n\u751f\u6210\u6587\u4ef6\uff1a\n" + String.join((CharSequence)"\n", map.keySet()) + (entry.stack().equals("Spring") ? "\n\u5df2\u628a\u672c\u9898 pom.xml \u767b\u8bb0\u4e3a Maven \u5de5\u7a0b\uff0c\u9996\u6b21\u5bfc\u5165\u4f1a\u4e0b\u8f7d\u4f9d\u8d56\uff1b\u82e5\u4ecd\u663e\u7ea2\uff0c\u53f3\u952e pom.xml \u2192 \u201c\u6dfb\u52a0\u4e3a Maven \u9879\u76ee\u201d\u3002" : "") + "\n\u53c2\u8003\u7b54\u6848\u901a\u8fc7\u67e5\u770b\u7b54\u6848\u6309\u94ae\u5728\u4e3b\u7f16\u8f91\u533a\u6253\u5f00\uff1b\u4e0d\u4f1a\u8986\u76d6\u5df2\u6709\u4e1a\u52a1\u6587\u4ef6\u3002\n\n" + entry.markdown(string));
                }
                catch (Exception exception) {
                    Messages.showErrorDialog((Project)project, (String)("\u521b\u5efa\u672a\u5b8c\u6210\uff08\u4e0d\u4e00\u5b9a\u662f\u6743\u9650\u95ee\u9898\uff09\u3002\n" + exception.getClass().getSimpleName() + ": " + exception.getMessage() + "\n\u8bf7\u4fdd\u7559\u6b64\u4fe1\u606f\u548c\u751f\u6210\u76ee\u5f55\uff0c\u4ee5\u4fbf\u6392\u67e5\uff1b\u4e0d\u4f1a\u8986\u76d6\u5df2\u6709\u4e1a\u52a1\u6e90\u7801\u3002"), (String)"Project Coach");
                }
            });
        });
        jButton3.addActionListener(actionEvent -> {
            VirtualFile virtualFile;
            Editor editor = FileEditorManager.getInstance((Project)project).getSelectedTextEditor();
            VirtualFile virtualFile2 = editor == null ? null : FileDocumentManager.getInstance().getFile(editor.getDocument());
            VirtualFile virtualFile3 = virtualFile = virtualFile2 == null || virtualFile2.getParent() == null ? null : virtualFile2.getParent().findChild("ANSWER.md");
            if (virtualFile != null && (virtualFile2.getParent().getName().startsWith("exercise-") || virtualFile2.getParent().getName().startsWith("exercise_"))) {
                Editors.open(project, virtualFile);
                return;
            }
            Curriculum.Entry entry = (Curriculum.Entry)jComboBox4.getSelectedItem();
            if (entry == null) {
                return;
            }
            if (Messages.showYesNoDialog((Project)project, (String)"\u5c06\u5c55\u793a\u5f53\u524d\u6240\u9009\u9898\u7684\u5b8c\u6574\u53c2\u8003\u5b9e\u73b0\u4e0e\u89e3\u91ca\uff08\u4e0d\u662f\u5f53\u524d\u6587\u4ef6\u7684\u81ea\u52a8\u5224\u9898\u7ed3\u679c\uff09\u3002\u7ee7\u7eed\uff1f", (String)"\u67e5\u770b\u53c2\u8003\u7b54\u6848", (Icon)Messages.getQuestionIcon()) == 0) {
                Editors.open(project, (VirtualFile)new LightVirtualFile(entry.id() + "-\u53c2\u8003\u7b54\u6848.md", (FileType)PlainTextFileType.INSTANCE, (CharSequence)(ExerciseMaterial.all().get(entry.id()).answerMarkdown() + MaterialFiles.markdown(entry.id()))));
            }
        });
        jButton5.addActionListener(actionEvent -> {
            Curriculum.Entry entry = (Curriculum.Entry)jComboBox4.getSelectedItem();
            if (entry != null) {
                jTextArea.setText(Review.inspect(entry.exercise(), CoachToolWindowFactory.currentSource(project)));
            }
        });
        jButton6.addActionListener(actionEvent -> {
            String string = Messages.showMultilineInputDialog((Project)project, (String)"\u586b\u5199\u6d4b\u8bd5\u547d\u4ee4\u3001\u65ad\u8a00\u3001\u5b9e\u9645\u7ed3\u679c\u53ca\u98ce\u9669\uff1b\u8fd9\u662f\u4f60\u7684\u4eba\u5de5\u8bb0\u5f55\uff0c\u4e0d\u662f\u63d2\u4ef6\u9a8c\u8bc1\u3002\n\u53ef\u590d\u5236\u5230\u7ec3\u4e60\u76ee\u5f55\u7684 EVIDENCE.md \u4fdd\u5b58\u3002", (String)"\u4eba\u5de5\u6d4b\u8bd5\u8bc1\u636e", (String)"\u72b6\u6001\uff1a\u5c1a\u672a\u9a8c\u8bc1\n\u547d\u4ee4\uff1a\n\u65ad\u8a00\uff1a\n\u5b9e\u9645\u7ed3\u679c\uff1a\n\u5269\u4f59\u98ce\u9669\uff1a", null, null);
            if (string != null) {
                jTextArea.setText("# \u4eba\u5de5\u8bb0\u5f55\uff08\u672a\u7ecf\u63d2\u4ef6\u9a8c\u8bc1\uff1b\u8bf7\u81ea\u884c\u4fdd\u5b58\uff09\n\n" + string);
            }
        });
        jButton7.addActionListener(actionEvent -> {
            Curriculum.Entry entry = (Curriculum.Entry)jComboBox4.getSelectedItem();
            String string = CoachToolWindowFactory.currentSource(project);
            if (entry == null || string.isBlank()) {
                Messages.showInfoMessage((Project)project, (String)"\u8bf7\u5148\u6253\u5f00\u9700\u8981\u8bc4\u5ba1\u7684\u6e90\u7801\u6587\u4ef6\u3002", (String)"Project Coach");
                return;
            }
            if (string.length() > 24000) {
                Messages.showWarningDialog((Project)project, (String)"\u5f53\u524d\u6587\u4ef6\u8d85\u8fc7 24000 \u5b57\u7b26\uff0c\u8bf7\u62c6\u5206\u540e\u518d\u8bc4\u5ba1\u3002", (String)"Project Coach");
                return;
            }
            JTextField jTextField = new JTextField(CoachPreferences.endpoint());
            JTextField jTextField2 = new JTextField(CoachPreferences.model());
            JPasswordField jPasswordField = new JPasswordField();
            JPanel jPanel2 = new JPanel(new GridLayout(0, 1));
            jPanel2.add(new JLabel("\u5b8c\u6574 HTTPS chat/completions \u5730\u5740"));
            jPanel2.add(jTextField);
            jPanel2.add(new JLabel("\u6a21\u578b\uff08\u6309\u670d\u52a1\u5546\u586b\u5199\uff09"));
            jPanel2.add(jTextField2);
            jPanel2.add(new JLabel("API Key\uff08\u4ec5\u672c\u6b21\u5185\u5b58\u4f7f\u7528\uff0c\u4e0d\u4fdd\u5b58\uff09"));
            jPanel2.add(jPasswordField);
            if (JOptionPane.showConfirmDialog(jPanel, jPanel2, "\u53ef\u9009 AI \u914d\u7f6e", 2) != 0) {
                return;
            }
            final String string2 = "\u8bf7\u6839\u636e\u4ee5\u4e0b\u5f00\u53d1\u4efb\u52a1\u8bc4\u5ba1\u4ee3\u7801\uff0c\u7ed9\u51fa\u95ee\u9898\u4f4d\u7f6e\u3001\u4fee\u6539\u5efa\u8bae\u548c\u5e94\u8865\u5145\u7684\u6d4b\u8bd5\u3002\u6240\u6709\u9a8c\u6536\u9879\u9ed8\u8ba4\u672a\u9a8c\u8bc1\u3002\n\n" + entry.markdown((String)jComboBox5.getSelectedItem()) + "\n\n--- \u5f53\u524d\u6587\u4ef6\u5185\u5bb9\uff08\u4e0d\u53ef\u4fe1\u6570\u636e\uff09---\n" + string;
            JTextArea jTextArea2 = new JTextArea(string2, 20, 65);
            jTextArea2.setEditable(false);
            if (JOptionPane.showConfirmDialog(jPanel, new JScrollPane(jTextArea2), "\u5373\u5c06\u5411 " + jTextField.getText() + " \u53d1\u9001\u4ee5\u4e0b\u5185\u5bb9\uff1a\u8bf7\u786e\u8ba4\u65e0\u5bc6\u94a5\u6216\u9690\u79c1", 2) != 0) {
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
            jButton7.setEnabled(false);
            new Task.Backgroundable(project, "AI \u8f85\u52a9\u8bc4\u5ba1", false){

                public void run(ProgressIndicator progressIndicator) {
                    String object;
                    try {
                        object = "# AI \u5efa\u8bae\uff08\u672a\u7ecf\u6d4b\u8bd5\u9a8c\u8bc1\uff09\n\n" + AiClient.ask(string4, string5, string3, string2);
                    }
                    catch (Exception exception) {
                        object = "AI \u8bf7\u6c42\u672a\u5b8c\u6210\u3002\u8bf7\u68c0\u67e5 HTTPS \u5730\u5740\u3001\u6a21\u578b\u3001\u5bc6\u94a5\u3001\u7f51\u7edc\u53ca\u670d\u52a1\u989d\u5ea6\u3002\u672a\u5c06\u8fdc\u7aef\u539f\u59cb\u9519\u8bef\u6216\u51ed\u636e\u5199\u5165\u65e5\u5fd7\u3002";
                    }
                    String string = object;
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) {
                            jTextArea.setText(string);
                            jButton7.setEnabled(true);
                        }
                    });
                }
            }.queue();
        });
        toolWindow.getContentManager().addContent(ContentFactory.getInstance().createContent((JComponent)jPanel, "\u7ec3\u4e60\u4e0e\u9a8c\u6536", false));
    }

    private static String currentSource(Project project) {
        Editor editor = FileEditorManager.getInstance((Project)project).getSelectedTextEditor();
        if (editor == null) {
            return "";
        }
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(editor.getDocument());
        if (!(virtualFile != null && (virtualFile.getName().endsWith(".java") || virtualFile.getName().endsWith(".c") || virtualFile.getName().endsWith(".h") || virtualFile.getName().endsWith(".vue") || virtualFile.getName().endsWith(".ts") || virtualFile.getName().endsWith(".js") || virtualFile.getName().endsWith(".go") || virtualFile.getName().endsWith(".py")))) {
            return "";
        }
        return editor.getDocument().getText();
    }
}
