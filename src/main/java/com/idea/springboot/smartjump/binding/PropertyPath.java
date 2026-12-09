package com.idea.springboot.smartjump.binding;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 配置项完整路径模型
 */
public final class PropertyPath {

    private final String canonicalKey;

    private final List<String> segments;

    public PropertyPath(@NotNull String canonicalKey, @NotNull List<String> segments) {
        this.canonicalKey = canonicalKey;
        this.segments = Collections.unmodifiableList(segments);
    }

    public static PropertyPath ofDotted(@NotNull String dottedKey) {
        if (dottedKey.isEmpty()) {
            return new PropertyPath("", Collections.emptyList());
        }
        String[] parts = dottedKey.split("\\.");
        return new PropertyPath(dottedKey, Arrays.asList(parts));
    }

    @NotNull
    public String getCanonicalKey() {
        return canonicalKey;
    }

    @NotNull
    public List<String> getSegments() {
        return segments;
    }
}