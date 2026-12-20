package cn.projectcoach;

import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import javax.swing.JOptionPane;

/** Select before starting a write command; never change the project's root model. */
final class PracticeLocation {
    private PracticeLocation() {}

    static VirtualFile choose(Project project, boolean cleanup) {
        TreeMap<String, VirtualFile> roots = new TreeMap<>();
        for (VirtualFile root : ProjectRootManager.getInstance(project).getContentSourceRoots()) {
            if (root.isValid() && root.isDirectory()) roots.put(root.getPath(), root);
        }
        if (cleanup) {
            // Keep old project-level exercises reachable without searching arbitrary directories.
            if (project.getBasePath() != null) {
                VirtualFile base = LocalFileSystem.getInstance().findFileByNioFile(Path.of(project.getBasePath()));
                if (base != null && hasPractice(base)) roots.put(base.getPath(), base);
            }
            roots.values().removeIf(root -> !hasPractice(root));
        }
        List<String> paths = choices(roots.keySet().toArray(String[]::new));
        if (paths.size() == 1) return roots.get(paths.getFirst());
        if (paths.size() > 1) {
            Object selected = JOptionPane.showInputDialog(null,
                    cleanup ? "选择要清理的练习所在源根（也列出旧版项目根位置）" : "选择生成代码框架的源根目录",
                    "Project Coach", JOptionPane.QUESTION_MESSAGE, null, paths.toArray(), paths.getFirst());
            return selected == null ? null : roots.get(selected.toString());
        }
        Messages.showInfoMessage(project,
                cleanup ? "未在项目源根或旧版项目根找到练习。可手动选择原生成位置。"
                        : "项目没有已配置的源根，请选择代码生成目录。插件不会自动修改源根配置；可先在 IDEA 中标记 Sources Root。",
                "选择源根目录");
        FileChooserDescriptor descriptor = new FileChooserDescriptor(false, true, false, false, false, false);
        descriptor.setTitle("选择代码源根目录");
        return FileChooser.chooseFile(descriptor, project, null);
    }

    static List<String> choices(String[] paths) {
        return Arrays.stream(paths).distinct().sorted().toList();
    }

    private static boolean hasPractice(VirtualFile root) {
        return root.findChild(PracticePackages.ROOT) != null || root.findChild("project-coach-practice") != null;
    }

    static String packageName(Project project, VirtualFile root, String directory) {
        String prefix = "";
        VirtualFile sourceRoot = com.intellij.openapi.roots.ProjectFileIndex.getInstance(project).getSourceRootForFile(root);
        if (sourceRoot != null && !sourceRoot.equals(root)) {
            String relative = com.intellij.openapi.vfs.VfsUtilCore.getRelativePath(root, sourceRoot, '/');
            if (relative != null && !relative.isBlank()) prefix = relative.replace('/', '.');
        }
        return PracticePackages.packageName(prefix, directory);
    }
}
