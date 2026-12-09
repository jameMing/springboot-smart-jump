package com.idea.springboot.smartjump.properties;

import com.idea.springboot.smartjump.binding.RelaxedBindingMatcher;
import com.idea.springboot.smartjump.util.PropertiesPsiUtil;
import com.intellij.lang.properties.IProperty;
import com.intellij.lang.properties.psi.PropertiesFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 仅在 Properties 插件可用时被反射加载
 */
public final class PropertiesFileIndexSupport {

    private static final String PROPERTIES_FILE_CLASS = "com.intellij.lang.properties.psi.PropertiesFile";

    private PropertiesFileIndexSupport() {
    }

    /**
     * 是否为 Properties 配置文件
     */
    public static boolean isPropertiesFile(@NotNull PsiFile psiFile) {
        return PROPERTIES_FILE_CLASS.equals(psiFile.getClass().getName()) || psiFile instanceof PropertiesFile;
    }

    /**
     * 在 .properties 文件中收集匹配键
     */
    public static void collectHits(
            @NotNull PsiFile psiFile,
            @NotNull String canonicalKey,
            @NotNull Set<PsiElement> results) {
        if (!(psiFile instanceof PropertiesFile)) {
            return;
        }
        PropertiesFile propertiesFile = (PropertiesFile) psiFile;
        for (IProperty property : propertiesFile.getProperties()) {
            String key = PropertiesPsiUtil.readKey(property);
            if (key != null && RelaxedBindingMatcher.pathsMatch(canonicalKey, key)) {
                if (property instanceof PsiElement) {
                    results.add((PsiElement) property);
                } else {
                    results.add(PropertiesPsiUtil.resolveKeyElement(property));
                }
            }
        }
    }
}