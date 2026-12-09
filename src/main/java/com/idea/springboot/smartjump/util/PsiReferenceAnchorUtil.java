package com.idea.springboot.smartjump.util;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiIdentifier;
import com.intellij.psi.PsiLiteralExpression;
import com.intellij.lang.properties.IProperty;
import com.intellij.psi.PsiNameIdentifierOwner;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.yaml.psi.YAMLKeyValue;
import org.jetbrains.yaml.psi.impl.YAMLScalarImpl;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 构造 PSI 引用锚点与相对 TextRange（host 必须与 ReferenceProvider 入参 element 一致）
 */
public final class PsiReferenceAnchorUtil {

    private PsiReferenceAnchorUtil() {
    }

    @Nullable
    public static ReferenceAnchor anchor(@NotNull PsiElement element) {
        if (element instanceof PsiField) {
            return anchorField((PsiField) element);
        }
        if (element instanceof PsiIdentifier) {
            return fullRangeAnchor(element);
        }
        if (element instanceof PsiLiteralExpression) {
            return fullRangeAnchor(element);
        }
        if (element instanceof PsiAnnotation) {
            return fullRangeAnchor(element);
        }
        return null;
    }

    @Nullable
    public static ReferenceAnchor anchorPropertiesConfigKey(@NotNull PsiElement element) {
        if (element instanceof IProperty) {
            IProperty property = (IProperty) element;
            if (!(property instanceof PsiElement)) {
                return null;
            }
            PsiElement propertyElement = (PsiElement) property;
            if (propertyElement.getTextLength() <= 0) {
                return null;
            }
            PsiElement key = PropertiesPsiUtil.resolveKeyElement(property);
            if (key != null && key.getTextLength() > 0) {
                TextRange range = key.getTextRangeInParent();
                if (range != null && !range.isEmpty()) {
                    return new ReferenceAnchor(propertyElement, range);
                }
            }
            return fullRangeAnchor(propertyElement);
        }
        return fullRangeAnchor(element);
    }

    @Nullable
    public static ReferenceAnchor anchorYamlConfigKey(@NotNull PsiElement element) {
        if (element instanceof YAMLKeyValue) {
            return anchorYamlKeyValue((YAMLKeyValue) element);
        }
        if (element instanceof YAMLScalarImpl) {
            return fullRangeAnchor(element);
        }
        return null;
    }

    @Nullable
    private static ReferenceAnchor anchorField(@NotNull PsiField field) {
        if (field.getTextLength() <= 0) {
            return null;
        }
        if (field instanceof PsiNameIdentifierOwner) {
            PsiElement name = ((PsiNameIdentifierOwner) field).getNameIdentifier();
            if (name != null && name.getTextLength() > 0) {
                TextRange range = name.getTextRangeInParent();
                if (range != null && !range.isEmpty()) {
                    return new ReferenceAnchor(field, range);
                }
            }
        }
        return fullRangeAnchor(field);
    }

    @Nullable
    private static ReferenceAnchor anchorYamlKeyValue(@NotNull YAMLKeyValue keyValue) {
        if (keyValue.getTextLength() <= 0) {
            return null;
        }
        PsiElement key = keyValue.getKey();
        if (key != null && key.getTextLength() > 0) {
            TextRange range = key.getTextRangeInParent();
            if (range != null && !range.isEmpty()) {
                return new ReferenceAnchor(keyValue, range);
            }
        }
        return fullRangeAnchor(keyValue);
    }

    @Nullable
    private static ReferenceAnchor fullRangeAnchor(@NotNull PsiElement element) {
        if (element.getTextLength() <= 0) {
            return null;
        }
        return new ReferenceAnchor(element, TextRange.create(0, element.getTextLength()));
    }

    public static final class ReferenceAnchor {

        private final PsiElement host;

        private final TextRange rangeInHost;

        public ReferenceAnchor(@NotNull PsiElement host, @NotNull TextRange rangeInHost) {
            this.host = host;
            this.rangeInHost = rangeInHost;
        }

        @NotNull
        public PsiElement getHost() {
            return host;
        }

        @NotNull
        public TextRange getRangeInHost() {
            return rangeInHost;
        }
    }
}