package com.idea.springboot.smartjump.navigation;

import com.idea.springboot.smartjump.reference.JavaConfigKeyHelper;
import com.idea.springboot.smartjump.service.ConfigKeySearchService;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 根据 Java 绑定点查找配置文件中的 PSI 目标
 */
public final class ConfigKeyNavigationService {

    private ConfigKeyNavigationService() {
    }

    @NotNull
    public static PsiElement[] findConfigTargetsForKey(
            @NotNull Project project,
            @NotNull PsiElement javaElement,
            @NotNull String canonicalKey) {
        if (canonicalKey.isEmpty()) {
            return PsiElement.EMPTY_ARRAY;
        }
        Set<PsiElement> targets = new LinkedHashSet<PsiElement>();
        Module module = ModuleUtilCore.findModuleForPsiElement(javaElement);
        targets.addAll(searchKey(project, module, canonicalKey));
        if (targets.isEmpty()) {
            return PsiElement.EMPTY_ARRAY;
        }
        return targets.toArray(new PsiElement[0]);
    }

    @NotNull
    public static PsiElement[] findConfigTargets(@NotNull Project project, @NotNull PsiElement element) {
        List<String> keys = JavaConfigKeyHelper.keysFromJavaElement(element);
        if (keys.isEmpty()) {
            return PsiElement.EMPTY_ARRAY;
        }
        Set<PsiElement> targets = resolveKeys(project, element, keys);
        if (targets.isEmpty()) {
            return PsiElement.EMPTY_ARRAY;
        }
        return targets.toArray(new PsiElement[0]);
    }

    @NotNull
    public static PsiElement[] findConfigTargetsAtOffset(
            @NotNull Project project,
            @NotNull PsiFile file,
            int offset,
            @Nullable Editor editor) {
        PsiElement leaf = file.findElementAt(offset);
        if (leaf == null) {
            return PsiElement.EMPTY_ARRAY;
        }
        PsiElement anchor = findJavaBindingAnchor(leaf);
        if (anchor == null) {
            return PsiElement.EMPTY_ARRAY;
        }
        return findConfigTargets(project, anchor);
    }

    @Nullable
    private static PsiElement findJavaBindingAnchor(@NotNull PsiElement leaf) {
        PsiElement current = leaf;
        int guard = 0;
        while (current != null && guard < 12) {
            guard++;
            List<String> keys = JavaConfigKeyHelper.keysFromJavaElement(current);
            if (!keys.isEmpty()) {
                return current;
            }
            if (current instanceof PsiFile) {
                break;
            }
            current = current.getParent();
        }
        return null;
    }

    @NotNull
    private static Set<PsiElement> resolveKeys(
            @NotNull Project project,
            @NotNull PsiElement javaElement,
            @NotNull List<String> keys) {
        Set<PsiElement> targets = new LinkedHashSet<PsiElement>();
        Module module = ModuleUtilCore.findModuleForPsiElement(javaElement);
        for (String key : keys) {
            if (key == null || key.isEmpty()) {
                continue;
            }
            targets.addAll(searchKey(project, module, key));
        }
        return targets;
    }

    @NotNull
    private static Collection<PsiElement> searchKey(
            @NotNull Project project,
            @Nullable Module preferredModule,
            @NotNull String canonicalKey) {
        Set<PsiElement> targets = new LinkedHashSet<PsiElement>();
        if (preferredModule != null) {
            targets.addAll(ConfigKeySearchService.findConfigKeyElements(project, preferredModule, canonicalKey));
        }
        for (Module module : ModuleManager.getInstance(project).getModules()) {
            targets.addAll(ConfigKeySearchService.findConfigKeyElements(project, module, canonicalKey));
        }
        targets.addAll(ConfigKeySearchService.findConfigKeyElementsInProject(project, canonicalKey));
        return targets;
    }
}