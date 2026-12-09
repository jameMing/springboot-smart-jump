package com.idea.springboot.smartjump.extract;

import com.idea.springboot.smartjump.binding.PropertyPath;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.yaml.psi.YAMLDocument;
import org.jetbrains.yaml.psi.YAMLKeyValue;
import org.jetbrains.yaml.psi.YAMLSequenceItem;
import org.jetbrains.yaml.psi.impl.YAMLScalarImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 从 YAML PSI 解析配置键路径
 */
public final class YamlPropertyPathExtractor {

    private YamlPropertyPathExtractor() {
    }

    @Nullable
    public static PropertyPath fromElement(@Nullable PsiElement element) {
        if (element == null) {
            return null;
        }
        YAMLKeyValue keyValue = findEnclosingKeyValue(element);
        if (keyValue == null) {
            return null;
        }
        if (isUnderValueSide(element, keyValue)) {
            return null;
        }
        List<String> segments = collectAncestorKeys(keyValue);
        if (segments.isEmpty()) {
            return null;
        }
        return new PropertyPath(join(segments), segments);
    }

    @Nullable
    private static YAMLKeyValue findEnclosingKeyValue(@NotNull PsiElement element) {
        if (element instanceof YAMLKeyValue) {
            return (YAMLKeyValue) element;
        }
        YAMLKeyValue keyValue = PsiTreeUtil.getParentOfType(element, YAMLKeyValue.class);
        if (keyValue != null) {
            return keyValue;
        }
        YAMLScalarImpl scalar = PsiTreeUtil.getParentOfType(element, YAMLScalarImpl.class);
        if (scalar != null) {
            PsiElement parent = scalar.getParent();
            if (parent instanceof YAMLKeyValue) {
                return (YAMLKeyValue) parent;
            }
        }
        return null;
    }

    private static boolean isUnderValueSide(@NotNull PsiElement element, @NotNull YAMLKeyValue keyValue) {
        if (element instanceof YAMLKeyValue && element.equals(keyValue)) {
            return false;
        }
        PsiElement value = keyValue.getValue();
        if (value == null) {
            return false;
        }
        if (element.equals(value)) {
            return true;
        }
        return PsiTreeUtil.isAncestor(value, element, false);
    }

    @NotNull
    private static List<String> collectAncestorKeys(@NotNull YAMLKeyValue leaf) {
        List<String> segments = new ArrayList<String>();
        YAMLKeyValue current = leaf;
        int guard = 0;
        while (current != null && guard < 64) {
            guard++;
            String keyText = current.getKeyText();
            if (keyText != null && !keyText.isEmpty()) {
                segments.add(0, keyText);
            }
            current = findParentKeyValue(current);
        }
        if (segments.isEmpty()) {
            return Collections.emptyList();
        }
        return segments;
    }

    @Nullable
    private static YAMLKeyValue findParentKeyValue(@NotNull YAMLKeyValue leaf) {
        PsiElement anchor = leaf.getParent();
        while (anchor != null) {
            if (anchor instanceof YAMLDocument || anchor instanceof YAMLSequenceItem) {
                return null;
            }
            if (anchor instanceof YAMLKeyValue) {
                return (YAMLKeyValue) anchor;
            }
            anchor = anchor.getParent();
        }
        return null;
    }

    @NotNull
    private static String join(@NotNull List<String> segments) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < segments.size(); i++) {
            if (i > 0) {
                builder.append('.');
            }
            builder.append(segments.get(i));
        }
        return builder.toString();
    }
}