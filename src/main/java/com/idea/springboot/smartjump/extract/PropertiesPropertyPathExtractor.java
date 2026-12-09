package com.idea.springboot.smartjump.extract;

import com.idea.springboot.smartjump.binding.PropertyPath;
import com.idea.springboot.smartjump.util.PropertiesPsiUtil;
import com.intellij.lang.properties.IProperty;
import com.intellij.lang.properties.psi.Property;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.Nullable;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 从 Properties PSI 解析配置键路径
 */
public final class PropertiesPropertyPathExtractor {

    private PropertiesPropertyPathExtractor() {
    }

    @Nullable
    public static PropertyPath fromElement(@Nullable PsiElement element) {
        if (element == null) {
            return null;
        }
        IProperty property = null;
        if (element instanceof Property) {
            property = (Property) element;
        } else if (element instanceof IProperty) {
            property = (IProperty) element;
        } else {
            PsiElement parent = element.getParent();
            if (parent instanceof Property) {
                property = (Property) parent;
            } else if (parent instanceof IProperty) {
                property = (IProperty) parent;
            }
        }
        if (property == null) {
            return null;
        }
        String key = PropertiesPsiUtil.readKey(property);
        if (key == null || key.isEmpty()) {
            return null;
        }
        return PropertyPath.ofDotted(key);
    }
}