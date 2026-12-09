package com.idea.springboot.smartjump.binding;

import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/07
 * @desc Spring Boot 松弛绑定段名匹配
 */
public final class RelaxedBindingMatcher {

    private RelaxedBindingMatcher() {
    }

    /**
     * 配置段名与 Java 字段名是否匹配
     */
    public static boolean segmentsMatch(@NotNull String configSegment, @NotNull String javaFieldName) {
        Set<String> variants = new HashSet<String>();
        addRelaxedVariants(javaFieldName, variants);
        String normalizedConfig = normalize(configSegment);
        for (String variant : variants) {
            if (variant.equals(normalizedConfig)) {
                return true;
            }
        }
        return normalize(javaFieldName).equals(normalizedConfig);
    }

    /**
     * 两段点分路径是否按段松弛相等
     */
    public static boolean pathsMatch(@NotNull String configDottedKey, @NotNull String javaDottedKey) {
        if (configDottedKey.equals(javaDottedKey)) {
            return true;
        }
        if (configDottedKey.isEmpty() || javaDottedKey.isEmpty()) {
            return configDottedKey.equals(javaDottedKey);
        }
        String[] configParts = configDottedKey.split("\\.");
        String[] javaParts = javaDottedKey.split("\\.");
        if (configParts.length != javaParts.length) {
            return false;
        }
        for (int i = 0; i < configParts.length; i++) {
            if (!segmentsMatch(configParts[i], javaParts[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * 配置路径与分段列表（Java 驼峰段）是否匹配
     */
    public static boolean pathsMatchSegments(@NotNull String configDottedKey, @NotNull List<String> javaSegments) {
        if (configDottedKey.isEmpty() && javaSegments.isEmpty()) {
            return true;
        }
        String[] configParts = configDottedKey.isEmpty() ? new String[0] : configDottedKey.split("\\.");
        if (configParts.length != javaSegments.size()) {
            return false;
        }
        for (int i = 0; i < configParts.length; i++) {
            if (!segmentsMatch(configParts[i], javaSegments.get(i))) {
                return false;
            }
        }
        return true;
    }

    @NotNull
    public static String toKebabCase(@NotNull String javaName) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < javaName.length(); i++) {
            char c = javaName.charAt(i);
            if (Character.isUpperCase(c)) {
                if (builder.length() > 0) {
                    builder.append('-');
                }
                builder.append(Character.toLowerCase(c));
            } else if (c == '_') {
                builder.append('-');
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    @NotNull
    private static String normalize(@NotNull String name) {
        return name.toLowerCase(Locale.ENGLISH).replace('_', '-');
    }

    private static void addRelaxedVariants(@NotNull String name, @NotNull Set<String> out) {
        out.add(normalize(name));
        out.add(toKebabCase(name).toLowerCase(Locale.ENGLISH));
        StringBuilder camelSplit = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c)) {
                if (camelSplit.length() > 0) {
                    camelSplit.append('-');
                }
                camelSplit.append(Character.toLowerCase(c));
            } else {
                camelSplit.append(c);
            }
        }
        out.add(camelSplit.toString());
        out.add(camelSplit.toString().replace('-', '_'));
    }
}