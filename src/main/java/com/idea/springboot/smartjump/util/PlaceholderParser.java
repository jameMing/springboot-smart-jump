package com.idea.springboot.smartjump.util;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 解析 @Value 占位符中的配置键
 */
public final class PlaceholderParser {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}:]+)");

    private PlaceholderParser() {
    }

    @NotNull
    public static List<String> extractPropertyKeys(@NotNull String expression) {
        if (expression.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> keys = new ArrayList<String>();
        Matcher matcher = PLACEHOLDER.matcher(expression);
        while (matcher.find()) {
            String key = matcher.group(1).trim();
            if (!key.isEmpty() && !keys.contains(key)) {
                keys.add(key);
            }
        }
        return keys;
    }
}