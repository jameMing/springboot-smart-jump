package com.idea.springboot.smartjump.util;

import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiAnnotationMemberValue;
import com.intellij.psi.PsiLiteralExpression;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 读取注解字符串属性值
 */
public final class AnnotationAttributeReader {

    private AnnotationAttributeReader() {
    }

    @Nullable
    public static String readString(@NotNull PsiAnnotation annotation, @NotNull String attributeName) {
        PsiAnnotationMemberValue value = annotation.findAttributeValue(attributeName);
        if (value == null && "value".equals(attributeName)) {
            value = annotation.findAttributeValue(null);
        }
        if (!(value instanceof PsiLiteralExpression)) {
            return null;
        }
        Object constant = ((PsiLiteralExpression) value).getValue();
        if (constant instanceof String) {
            return (String) constant;
        }
        return null;
    }
}