package com.idea.springboot.smartjump.properties;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 避免主插件在 Properties 未启用时加载 Properties PSI 类
 */
public final class PropertiesFileIndexBridge {

    private static final String PROPERTIES_FILE_CLASS = "com.intellij.lang.properties.psi.PropertiesFile";

    private static final String SUPPORT_CLASS = "com.idea.springboot.smartjump.properties.PropertiesFileIndexSupport";

    private static volatile Boolean available;

    private PropertiesFileIndexBridge() {
    }

    public static boolean isPropertiesFile(@NotNull PsiFile psiFile) {
        return isPropertiesPluginAvailable() && PROPERTIES_FILE_CLASS.equals(psiFile.getClass().getName());
    }

    public static void collectHits(
            @NotNull PsiFile psiFile,
            @NotNull String canonicalKey,
            @NotNull Set<PsiElement> results) {
        if (!isPropertiesPluginAvailable()) {
            return;
        }
        try {
            Method method = Class.forName(SUPPORT_CLASS).getMethod("collectHits", PsiFile.class, String.class, Set.class);
            method.invoke(null, psiFile, canonicalKey, results);
        } catch (Throwable ignored) {
            // Properties 插件未启用时忽略
        }
    }

    private static boolean isPropertiesPluginAvailable() {
        if (available != null) {
            return available.booleanValue();
        }
        try {
            Class.forName(PROPERTIES_FILE_CLASS);
            available = Boolean.TRUE;
        } catch (Throwable throwable) {
            available = Boolean.FALSE;
        }
        return available.booleanValue();
    }
}