package cn.projectcoach;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ContentEntry;
import com.intellij.openapi.roots.ModifiableRootModel;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.ProjectFileIndex;
import com.intellij.openapi.vfs.VirtualFile;
import java.util.List;

/**
 * Spring 练习目录自带 pom.xml；只有把它登记成 Maven 工程，IDEA 才会解析依赖并把
 * org.springframework.* 挂到类路径上。这里用反射调用 Maven 插件 API，插件缺失或被
 * 禁用时静默跳过，不影响生成与验收。
 */
final class SpringProjectLink {
    private SpringProjectLink() {}

    static void link(Project project, VirtualFile exerciseDirectory) {
        if (exerciseDirectory.findChild("pom.xml") == null) return;
        ApplicationManager.getApplication().invokeLater(() -> {
            try {
                Class<?> managerType = Class.forName("org.jetbrains.idea.maven.project.MavenProjectsManager");
                Object manager = managerType.getMethod("getInstance", Project.class).invoke(null, project);
                boolean managed = (Boolean) managerType.getMethod("isManagedFile", VirtualFile.class).invoke(manager, exerciseDirectory.findChild("pom.xml"));
                if (!managed) {
                    managerType.getMethod("addManagedFiles", List.class).invoke(manager, List.of(exerciseDirectory.findChild("pom.xml")));
                }
                managerType.getMethod("scheduleImportAndResolve").invoke(manager);
            } catch (Throwable ignored) {
                // Maven 插件不可用：练习与验收仍可用，依赖需用户手动导入。
            }
            ReadAction.run(() -> excludeFromHostModule(project, exerciseDirectory));
        });
    }

    /** 练习目录独立成 Maven 模块后，从宿主模块排除它，避免同一份源码被编译两次。 */
    private static void excludeFromHostModule(Project project, VirtualFile directory) {
        try {
            Module module = ProjectFileIndex.getInstance(project).getModuleForFile(directory);
            if (module == null) return;
            ModuleRootManager roots = ModuleRootManager.getInstance(module);
            ModifiableRootModel model = roots.getModifiableModel();
            boolean changed = false;
            for (ContentEntry entry : model.getContentEntries()) {
                VirtualFile root = entry.getFile();
                if (!root.getPath().equals(directory.getPath()) && directory.getPath().startsWith(root.getPath() + "/")) {
                    for (VirtualFile excluded : entry.getExcludeFolderFiles()) {
                        if (excluded.equals(directory)) return;
                    }
                    entry.addExcludeFolder(directory);
                    changed = true;
                }
            }
            if (changed) model.commit(); else model.dispose();
        } catch (Throwable ignored) {
        }
    }
}