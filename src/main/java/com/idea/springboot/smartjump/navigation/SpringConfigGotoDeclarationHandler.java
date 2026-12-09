package com.idea.springboot.smartjump.navigation;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author jame
 * @date 2026/12/08
 * @desc Java 绑定点 Ctrl+B 跳转到 yml/properties（补充 PsiReference 在声明处不生效的问题）
 */
public class SpringConfigGotoDeclarationHandler implements GotoDeclarationHandler {

    @Nullable
    @Override
    public PsiElement[] getGotoDeclarationTargets(
            @Nullable PsiElement sourceElement,
            int offset,
            Editor editor) {
        if (sourceElement == null || editor == null) {
            return PsiElement.EMPTY_ARRAY;
        }
        PsiFile file = sourceElement.getContainingFile();
        if (file == null) {
            return PsiElement.EMPTY_ARRAY;
        }
        if (!"JAVA".equalsIgnoreCase(file.getLanguage().getID())) {
            return PsiElement.EMPTY_ARRAY;
        }
        return ConfigKeyNavigationService.findConfigTargetsAtOffset(
                file.getProject(),
                file,
                editor.getCaretModel().getOffset(),
                editor);
    }

    @Nullable
    @Override
    public String getActionText(com.intellij.openapi.actionSystem.DataContext context) {
        return "配置键 (application.yml / .properties)";
    }
}