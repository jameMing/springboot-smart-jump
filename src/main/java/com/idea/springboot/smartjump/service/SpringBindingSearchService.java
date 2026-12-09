package com.idea.springboot.smartjump.service;

import com.idea.springboot.smartjump.SpringAnnotationNames;
import com.idea.springboot.smartjump.binding.RelaxedBindingMatcher;
import com.idea.springboot.smartjump.util.AnnotationAttributeReader;
import com.idea.springboot.smartjump.util.PlaceholderParser;
import com.idea.springboot.smartjump.util.SpringAnnotationQueryHelper;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiMember;
import com.intellij.psi.PsiModifierListOwner;
import com.intellij.psi.PsiType;
import com.intellij.psi.PsiClassType;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 配置键与 Spring Java 绑定点互查
 */
public final class SpringBindingSearchService {

    private SpringBindingSearchService() {
    }

    @NotNull
    public static Collection<PsiElement> findJavaTargets(
            @NotNull Project project,
            @NotNull String canonicalKey) {
        if (canonicalKey.isEmpty()) {
            return Collections.emptyList();
        }
        GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        results.addAll(findConfigurationPropertiesTargets(project, scope, canonicalKey));
        results.addAll(findValueTargets(project, scope, canonicalKey));
        results.addAll(findConditionalOnPropertyTargets(project, scope, canonicalKey));
        return new ArrayList<PsiElement>(results);
    }

    @NotNull
    public static String buildKeyFromConfigurationField(
            @NotNull PsiClass rootClass,
            @NotNull String prefix,
            @NotNull PsiField field) {
        List<String> path = fieldPathFromRoot(rootClass, field);
        StringBuilder builder = new StringBuilder(prefix);
        for (int i = 0; i < path.size(); i++) {
            builder.append('.');
            builder.append(RelaxedBindingMatcher.toKebabCase(path.get(i)));
        }
        return builder.toString();
    }

    @Nullable
    public static PsiClass findConfigurationPropertiesClass(@NotNull PsiField field) {
        PsiClass containing = field.getContainingClass();
        while (containing != null) {
            if (SpringAnnotationQueryHelper.hasAnnotation(containing, SpringAnnotationNames.CONFIGURATION_PROPERTIES)) {
                return containing;
            }
            containing = containing.getContainingClass();
        }
        return null;
    }

    @NotNull
    private static Collection<PsiElement> findConfigurationPropertiesTargets(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String canonicalKey) {
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        Collection<PsiClass> owners = SpringAnnotationQueryHelper.findClassesWithAnnotation(
                project, scope, SpringAnnotationNames.CONFIGURATION_PROPERTIES);
        for (PsiClass configurationClass : owners) {
            String prefix = readConfigurationPrefix(configurationClass);
            if (prefix == null || prefix.isEmpty()) {
                continue;
            }
            if (!canonicalKey.equals(prefix) && !canonicalKey.startsWith(prefix + ".")) {
                continue;
            }
            if (canonicalKey.equals(prefix)) {
                results.add(configurationClass);
                continue;
            }
            String remainder = canonicalKey.substring(prefix.length() + 1);
            PsiField targetField = resolveFieldPath(configurationClass, remainder);
            if (targetField != null) {
                results.add(targetField);
            }
        }
        return results;
    }

    @Nullable
    private static PsiField resolveFieldPath(@NotNull PsiClass rootClass, @NotNull String dottedRemainder) {
        if (dottedRemainder.isEmpty()) {
            return null;
        }
        String[] segments = dottedRemainder.split("\\.");
        PsiClass currentClass = rootClass;
        PsiField lastField = null;
        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];
            PsiField field = findFieldRelaxed(currentClass, segment);
            if (field == null) {
                return null;
            }
            lastField = field;
            if (i == segments.length - 1) {
                return field;
            }
            PsiType type = field.getType();
            if (!(type instanceof PsiClassType)) {
                return null;
            }
            PsiClass resolved = ((PsiClassType) type).resolve();
            if (resolved == null) {
                return null;
            }
            currentClass = resolved;
        }
        return lastField;
    }

    @Nullable
    private static PsiField findFieldRelaxed(@NotNull PsiClass psiClass, @NotNull String configSegment) {
        for (PsiField field : psiClass.getAllFields()) {
            if (field.hasModifierProperty("static")) {
                continue;
            }
            if (RelaxedBindingMatcher.segmentsMatch(configSegment, field.getName())) {
                return field;
            }
        }
        return null;
    }

    @NotNull
    private static List<String> fieldPathFromRoot(@NotNull PsiClass rootClass, @NotNull PsiField targetField) {
        List<String> names = new ArrayList<String>();
        PsiField currentField = targetField;
        PsiClass containing = targetField.getContainingClass();
        int guard = 0;
        while (containing != null && !containing.equals(rootClass) && guard < 32) {
            guard++;
            names.add(0, currentField.getName());
            PsiClass parentClass = containing.getContainingClass();
            if (parentClass == null) {
                break;
            }
            PsiField parentField = findFieldWithType(parentClass, containing);
            if (parentField == null) {
                break;
            }
            currentField = parentField;
            containing = parentClass;
        }
        if (names.isEmpty()) {
            names.add(targetField.getName());
        } else if (containing != null && containing.equals(rootClass) && currentField != targetField) {
            names.add(0, currentField.getName());
        }
        return names;
    }

    @Nullable
    private static PsiField findFieldWithType(@NotNull PsiClass owner, @NotNull PsiClass fieldType) {
        for (PsiField field : owner.getAllFields()) {
            PsiType type = field.getType();
            if (!(type instanceof PsiClassType)) {
                continue;
            }
            PsiClass resolved = ((PsiClassType) type).resolve();
            if (fieldType.equals(resolved)) {
                return field;
            }
        }
        return null;
    }

    @Nullable
    private static String readConfigurationPrefix(@NotNull PsiClass configurationClass) {
        PsiAnnotation annotation = resolveAnnotation(configurationClass, SpringAnnotationNames.CONFIGURATION_PROPERTIES);
        if (annotation == null) {
            return null;
        }
        String prefix = readAnnotationStringAttribute(annotation, "prefix");
        if (prefix != null && !prefix.isEmpty()) {
            return prefix;
        }
        return readAnnotationStringAttribute(annotation, "value");
    }

    @NotNull
    private static Collection<PsiElement> findValueTargets(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String canonicalKey) {
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        Collection<PsiMember> members = SpringAnnotationQueryHelper.findMembersWithAnnotation(
                project, scope, SpringAnnotationNames.VALUE);
        for (PsiMember member : members) {
            if (!(member instanceof PsiModifierListOwner)) {
                continue;
            }
            PsiModifierListOwner owner = (PsiModifierListOwner) member;
            PsiAnnotation valueAnnotation = owner.getModifierList() != null
                    ? owner.getModifierList().findAnnotation(SpringAnnotationNames.VALUE)
                    : null;
            if (valueAnnotation == null && owner.getModifierList() != null) {
                for (PsiAnnotation candidate : owner.getModifierList().getAnnotations()) {
                    if (SpringAnnotationNames.VALUE.equals(candidate.getQualifiedName())) {
                        valueAnnotation = candidate;
                        break;
                    }
                }
            }
            if (valueAnnotation == null) {
                continue;
            }
            String expression = readAnnotationStringAttribute(valueAnnotation, "value");
            if (expression == null) {
                continue;
            }
            List<String> keys = PlaceholderParser.extractPropertyKeys(expression);
            for (String key : keys) {
                if (key.equals(canonicalKey) || RelaxedBindingMatcher.pathsMatch(canonicalKey, key)) {
                    results.add(member);
                    break;
                }
            }
        }
        return results;
    }

    @NotNull
    private static Collection<PsiElement> findConditionalOnPropertyTargets(
            @NotNull Project project,
            @NotNull GlobalSearchScope scope,
            @NotNull String canonicalKey) {
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        Collection<PsiMember> members = SpringAnnotationQueryHelper.findMembersWithAnnotation(
                project, scope, SpringAnnotationNames.CONDITIONAL_ON_PROPERTY);
        for (PsiMember member : members) {
            if (!(member instanceof PsiModifierListOwner)) {
                continue;
            }
            PsiModifierListOwner owner = (PsiModifierListOwner) member;
            PsiAnnotation annotation = resolveAnnotation(owner, SpringAnnotationNames.CONDITIONAL_ON_PROPERTY);
            if (annotation == null) {
                continue;
            }
            List<String> keys = readConditionalPropertyKeys(annotation);
            for (String key : keys) {
                if (key.equals(canonicalKey) || RelaxedBindingMatcher.pathsMatch(canonicalKey, key)) {
                    results.add(member);
                    break;
                }
            }
        }
        return results;
    }

    @Nullable
    private static PsiAnnotation resolveAnnotation(@NotNull PsiModifierListOwner owner, @NotNull String fqn) {
        if (owner.getModifierList() == null) {
            return null;
        }
        PsiAnnotation annotation = owner.getModifierList().findAnnotation(fqn);
        if (annotation != null) {
            return annotation;
        }
        for (PsiAnnotation candidate : owner.getModifierList().getAnnotations()) {
            if (fqn.equals(candidate.getQualifiedName())) {
                return candidate;
            }
        }
        return null;
    }

    @NotNull
    private static List<String> readConditionalPropertyKeys(@NotNull PsiAnnotation annotation) {
        List<String> keys = new ArrayList<String>();
        String prefix = readAnnotationStringAttribute(annotation, "prefix");
        if (prefix == null) {
            prefix = "";
        }
        String singleName = readAnnotationStringAttribute(annotation, "name");
        if (singleName != null && !singleName.isEmpty()) {
            keys.add(combinePrefix(prefix, singleName));
        }
        String valueAttr = readAnnotationStringAttribute(annotation, "value");
        if (valueAttr != null && !valueAttr.isEmpty()) {
            keys.add(combinePrefix(prefix, valueAttr));
        }
        return keys;
    }

    @NotNull
    private static String combinePrefix(@NotNull String prefix, @NotNull String name) {
        if (prefix.isEmpty()) {
            return name;
        }
        if (name.contains(".")) {
            return name;
        }
        return prefix + "." + name;
    }

    @Nullable
    private static String readAnnotationStringAttribute(@NotNull PsiAnnotation annotation, @NotNull String name) {
        return AnnotationAttributeReader.readString(annotation, name);
    }
}