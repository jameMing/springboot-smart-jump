package com.idea.springboot.smartjump.ui;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 帮助菜单：显示微信赞赏码
 */
public class ShowDonateDialogAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        DonateDialog dialog = new DonateDialog(project);
        dialog.show();
    }
}