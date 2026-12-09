package com.idea.springboot.smartjump.util;

import com.intellij.lang.ASTNode;
import com.intellij.lang.properties.IProperty;
import com.intellij.lang.properties.psi.impl.PropertyImpl;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author jame
 * @date 2026/12/07
 * @desc Properties 文件键节点 PSI 工具
 */
public final class PropertiesPsiUtil {

    private PropertiesPsiUtil() {
    }

    @NotNull
    public static PsiElement resolveKeyElement(@NotNull IProperty property) {
        if (property instanceof PropertyImpl) {
            PropertyImpl propertyImpl = (PropertyImpl) property;
            PsiElement nameIdentifier = propertyImpl.getNameIdentifier();
            if (nameIdentifier != null) {
                return nameIdentifier;
            }
            ASTNode keyNode = propertyImpl.getKeyNode();
            if (keyNode != null) {
                PsiElement keyPsi = keyNode.getPsi();
                if (keyPsi != null) {
                    return keyPsi;
                }
            }
        }
        PsiElement psi = property.getPsiElement();
        if (psi != null) {
            return psi;
        }
        if (property instanceof PsiElement) {
            return (PsiElement) property;
        }
        throw new IllegalStateException("Cannot resolve properties key PSI");
    }

    @Nullable
    public static String readKey(@NotNull IProperty property) {
        return property.getKey();
    }
}