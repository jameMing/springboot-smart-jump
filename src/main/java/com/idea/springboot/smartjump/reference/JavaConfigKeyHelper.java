package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.SpringAnnotationNames;
import com.idea.springboot.smartjump.service.SpringBindingSearchService;
import com.idea.springboot.smartjump.util.PlaceholderParser;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiLiteralExpression;
import com.idea.springboot.smartjump.util.AnnotationAttributeReader;
import com.idea.springboot.smartjump.util.SpringAnnotationQueryHelper;
import com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 从 Java PSI 元素推导 Spring 配置键
 */
public final class JavaConfigKeyHelper {

    private JavaConfigKeyHelper() {
    }

    @NotNull
    public static List<String> keysFromJavaElement(@NotNull PsiElement element) {
        List<String> fromField = keysFromConfigurationField(element);
        if (!fromField.isEmpty()) {
            return fromField;
        }
        List<String> fromValueField = keysFromValueFieldAnnotation(element);
        if (!fromValueField.isEmpty()) {
            return fromValueField;
        }
        List<String> fromValue = keysFromValueLiteral(element);
        if (!fromValue.isEmpty()) {
            return fromValue;
        }
        List<String> fromConditional = keysFromConditionalAnnotation(element);
        if (!fromConditional.isEmpty()) {
            return fromConditional;
        }
        return Collections.emptyList();
    }

    @NotNull
    private static List<String> keysFromConfigurationField(@NotNull PsiElement element) {
        PsiField field = resolveField(element);
        if (field == null) {
            return Collections.emptyList();
        }
        PsiClass configurationClass = SpringBindingSearchService.findConfigurationPropertiesClass(field);
        if (configurationClass == null) {
            return Collections.emptyList();
        }
        String prefix = readConfigurationPrefix(configurationClass);
        if (prefix == null || prefix.isEmpty()) {
            return Collections.emptyList();
        }
        String key = SpringBindingSearchService.buildKeyFromConfigurationField(configurationClass, prefix, field);
        return Collections.singletonList(key);
    }

    @NotNull
    private static List<String> keysFromValueFieldAnnotation(@NotNull PsiElement element) {
        PsiField field = resolveField(element);
        if (field == null || field.getModifierList() == null) {
            return Collections.emptyList();
        }
        PsiAnnotation valueAnnotation = field.getModifierList().findAnnotation(SpringAnnotationNames.VALUE);
        if (valueAnnotation == null) {
            for (PsiAnnotation candidate : field.getModifierList().getAnnotations()) {
                if (SpringAnnotationNames.VALUE.equals(candidate.getQualifiedName())) {
                    valueAnnotation = candidate;
                    break;
                }
            }
        }
        if (valueAnnotation == null) {
            return Collections.emptyList();
        }
        String expression = readAnnotationString(valueAnnotation, "value");
        if (expression == null) {
            return Collections.emptyList();
        }
        return PlaceholderParser.extractPropertyKeys(expression);
    }

    @NotNull
    private static List<String> keysFromValueLiteral(@NotNull PsiElement element) {
        PsiLiteralExpression literal = PsiTreeUtil.getParentOfType(element, PsiLiteralExpression.class);
        if (literal == null) {
            return Collections.emptyList();
        }
        PsiAnnotation valueAnnotation = findParentAnnotation(literal, SpringAnnotationNames.VALUE);
        if (valueAnnotation == null) {
            return Collections.emptyList();
        }
        String expression = readAnnotationString(valueAnnotation, "value");
        if (expression == null) {
            return Collections.emptyList();
        }
        return PlaceholderParser.extractPropertyKeys(expression);
    }

    @NotNull
    private static List<String> keysFromConditionalAnnotation(@NotNull PsiElement element) {
        PsiAnnotation annotation = PsiTreeUtil.getParentOfType(element, PsiAnnotation.class);
        if (annotation == null || !SpringAnnotationNames.CONDITIONAL_ON_PROPERTY.equals(annotation.getQualifiedName())) {
            return Collections.emptyList();
        }
        List<String> keys = new ArrayList<String>();
        String prefix = readAnnotationString(annotation, "prefix");
        if (prefix == null) {
            prefix = "";
        }
        String name = readAnnotationString(annotation, "name");
        if (name != null && !name.isEmpty()) {
            keys.add(combine(prefix, name));
        }
        String value = readAnnotationString(annotation, "value");
        if (value != null && !value.isEmpty()) {
            keys.add(combine(prefix, value));
        }
        return keys;
    }

    @Nullable
    private static PsiAnnotation findParentAnnotation(@NotNull PsiElement element, @NotNull String fqn) {
        PsiAnnotation annotation = PsiTreeUtil.getParentOfType(element, PsiAnnotation.class);
        if (annotation != null && fqn.equals(annotation.getQualifiedName())) {
            return annotation;
        }
        return null;
    }

    @Nullable
    private static String readConfigurationPrefix(@NotNull PsiClass configurationClass) {
        if (!SpringAnnotationQueryHelper.hasAnnotation(configurationClass, SpringAnnotationNames.CONFIGURATION_PROPERTIES)) {
            return null;
        }
        PsiAnnotation annotation = resolveConfigurationPropertiesAnnotation(configurationClass);
        if (annotation == null) {
            return null;
        }
        String prefix = readAnnotationString(annotation, "prefix");
        if (prefix != null && !prefix.isEmpty()) {
            return prefix;
        }
        return readAnnotationString(annotation, "value");
    }

    @Nullable
    private static String readAnnotationString(@NotNull PsiAnnotation annotation, @NotNull String attributeName) {
        return AnnotationAttributeReader.readString(annotation, attributeName);
    }

    @NotNull
    private static String combine(@NotNull String prefix, @NotNull String name) {
        if (prefix.isEmpty()) {
            return name;
        }
        if (name.contains(".")) {
            return name;
        }
        return prefix + "." + name;
    }

    @Nullable
    private static PsiAnnotation resolveConfigurationPropertiesAnnotation(@NotNull PsiClass configurationClass) {
        if (configurationClass.getModifierList() == null) {
            return null;
        }
        PsiAnnotation annotation = configurationClass.getModifierList()
                .findAnnotation(SpringAnnotationNames.CONFIGURATION_PROPERTIES);
        if (annotation != null) {
            return annotation;
        }
        for (PsiAnnotation candidate : configurationClass.getModifierList().getAnnotations()) {
            if (SpringAnnotationNames.CONFIGURATION_PROPERTIES.equals(candidate.getQualifiedName())) {
                return candidate;
            }
        }
        return null;
    }

    @Nullable
    private static PsiField resolveField(@NotNull PsiElement element) {
        if (element instanceof PsiField) {
            return (PsiField) element;
        }
        return PsiTreeUtil.getParentOfType(element, PsiField.class);
    }
}