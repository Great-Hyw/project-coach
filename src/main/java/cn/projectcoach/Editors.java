package cn.projectcoach;

import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.FileEditorOpenRequest;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

/**
 * 主编辑区打开文件的统一入口。
 * 2026.3 起 FileEditorManager 的同步 openFile/openTextEditor 全部标记弃用，
 * 新入口是 requestOpenFile；磁盘上的真实文件走新入口，内存预览文件仍走旧入口。
 */
final class Editors {

    private Editors() {
    }

    @SuppressWarnings("deprecation")
    static void open(Project project, VirtualFile file) {
        if (project == null || file == null || project.isDisposed()) return;
        FileEditorManager manager = FileEditorManager.getInstance(project);
        if (file.isInLocalFileSystem()) {
            manager.requestOpenFile(file, FileEditorOpenRequest.withFocus(true));
        } else {
            manager.openFile(file, true);
        }
    }
}