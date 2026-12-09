package com.idea.springboot.smartjump.ui;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.options.ShowSettingsUtil;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 打开赞赏与支持设置页
 */
public class OpenSupportSettingsAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        ShowSettingsUtil.getInstance().showSettingsDialog(project, SpringBootSmartJumpSupportConfigurable.class);
    }
}