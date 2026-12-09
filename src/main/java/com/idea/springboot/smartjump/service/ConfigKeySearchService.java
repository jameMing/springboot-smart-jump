package com.idea.springboot.smartjump.service;

import com.idea.springboot.smartjump.binding.RelaxedBindingMatcher;
import com.idea.springboot.smartjump.util.ConfigResourceCollector;
import com.idea.springboot.smartjump.properties.PropertiesFileIndexBridge;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.yaml.psi.YAMLDocument;
import org.jetbrains.yaml.psi.YAMLFile;
import org.jetbrains.yaml.psi.YAMLKeyValue;
import org.jetbrains.yaml.psi.YAMLMapping;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 在配置文件资源中定位配置键 PSI 节点
 */
public final class ConfigKeySearchService {

    private ConfigKeySearchService() {
    }

    @NotNull
    public static Collection<PsiElement> findConfigKeyElements(
            @NotNull Project project,
            @NotNull Module module,
            @NotNull String canonicalKey) {
        if (canonicalKey.isEmpty()) {
            return Collections.emptyList();
        }
        PsiManager psiManager = PsiManager.getInstance(project);
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        Collection<VirtualFile> configFiles = ConfigResourceCollector.collectForScope(module, project);
        indexConfigFiles(psiManager, configFiles, canonicalKey, results);
        return new ArrayList<PsiElement>(results);
    }

    @NotNull
    public static Collection<PsiElement> findConfigKeyElementsInProject(
            @NotNull Project project,
            @NotNull String canonicalKey) {
        if (canonicalKey.isEmpty()) {
            return Collections.emptyList();
        }
        PsiManager psiManager = PsiManager.getInstance(project);
        Set<PsiElement> results = new LinkedHashSet<PsiElement>();
        Collection<VirtualFile> configFiles = ConfigResourceCollector.collectForProject(project);
        indexConfigFiles(psiManager, configFiles, canonicalKey, results);
        return new ArrayList<PsiElement>(results);
    }

    private static void indexConfigFiles(
            @NotNull PsiManager psiManager,
            @NotNull Collection<VirtualFile> configFiles,
            @NotNull String canonicalKey,
            @NotNull Set<PsiElement> results) {
        for (VirtualFile virtualFile : configFiles) {
            PsiFile psiFile = psiManager.findFile(virtualFile);
            if (psiFile instanceof YAMLFile) {
                collectYamlHits((YAMLFile) psiFile, canonicalKey, results);
            } else if (PropertiesFileIndexBridge.isPropertiesFile(psiFile)) {
                PropertiesFileIndexBridge.collectHits(psiFile, canonicalKey, results);
            }
        }
    }

    private static void collectYamlHits(
            @NotNull YAMLFile yamlFile,
            @NotNull String canonicalKey,
            @NotNull Set<PsiElement> results) {
        for (YAMLDocument document : yamlFile.getDocuments()) {
            PsiElement top = document.getTopLevelValue();
            if (top instanceof YAMLMapping) {
                visitYamlMapping((YAMLMapping) top, new ArrayList<String>(), canonicalKey, results);
            }
        }
    }

    private static void visitYamlMapping(
            @NotNull YAMLMapping mapping,
            @NotNull List<String> pathPrefix,
            @NotNull String canonicalKey,
            @NotNull Set<PsiElement> results) {
        for (YAMLKeyValue keyValue : mapping.getKeyValues()) {
            List<String> path = new ArrayList<String>(pathPrefix);
            String segment = keyValue.getKeyText();
            if (segment == null || segment.isEmpty()) {
                continue;
            }
            path.add(segment);
            String dotted = joinPath(path);
            if (configKeysMatch(canonicalKey, dotted)) {
                results.add(keyValue);
            }
            PsiElement value = keyValue.getValue();
            if (value instanceof YAMLMapping) {
                visitYamlMapping((YAMLMapping) value, path, canonicalKey, results);
            }
        }
    }

    private static boolean configKeysMatch(@NotNull String canonicalKey, @NotNull String yamlDottedKey) {
        if (canonicalKey.equals(yamlDottedKey)) {
            return true;
        }
        return RelaxedBindingMatcher.pathsMatch(canonicalKey, yamlDottedKey);
    }

    @NotNull
    private static String joinPath(@NotNull List<String> segments) {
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