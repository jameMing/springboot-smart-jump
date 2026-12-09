package com.idea.springboot.smartjump.util;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileVisitor;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import com.intellij.psi.util.PsiModificationTracker;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 收集 Spring Boot 常用配置文件（含 main/test 的 resources 目录）
 */
public final class ConfigResourceCollector {

    private ConfigResourceCollector() {
    }

    @NotNull
    public static Collection<VirtualFile> collectForModule(@NotNull Module module) {
        if (module.isDisposed() || module.getProject().isDisposed()) {
            return Collections.emptyList();
        }
        return CachedValuesManager.getManager(module.getProject()).getCachedValue(module, new CachedValueProvider<Collection<VirtualFile>>() {
            @NotNull
            @Override
            public Result<Collection<VirtualFile>> compute() {
                ModuleRootManager rootManager = ModuleRootManager.getInstance(module);
                Set<VirtualFile> files = new HashSet<VirtualFile>();
                for (VirtualFile root : rootManager.getContentRoots()) {
                    collectUnderRoot(root, files);
                }
                return CachedValueProvider.Result.create(
                        new ArrayList<VirtualFile>(files),
                        PsiModificationTracker.MODIFICATION_COUNT);
            }
        });
    }

    @NotNull
    public static Collection<VirtualFile> collectForProject(@NotNull Project project) {
        if (project.isDisposed()) {
            return Collections.emptyList();
        }
        return CachedValuesManager.getManager(project).getCachedValue(project, new CachedValueProvider<Collection<VirtualFile>>() {
            @NotNull
            @Override
            public Result<Collection<VirtualFile>> compute() {
                Set<VirtualFile> files = new HashSet<VirtualFile>();
                for (VirtualFile root : ProjectRootManager.getInstance(project).getContentRoots()) {
                    collectUnderRoot(root, files);
                }
                return CachedValueProvider.Result.create(
                        new ArrayList<VirtualFile>(files),
                        PsiModificationTracker.MODIFICATION_COUNT);
            }
        });
    }

    private static void collectUnderRoot(@NotNull VirtualFile root, @NotNull Set<VirtualFile> out) {
        if (!root.isValid()) {
            return;
        }
        if (!root.isDirectory()) {
            addConfigFileIfMatch(root, out);
            return;
        }
        VfsUtil.visitChildrenRecursively(root, new VirtualFileVisitor<Void>(VirtualFileVisitor.NO_FOLLOW_SYMLINKS) {
            @Override
            public boolean visitFile(@NotNull VirtualFile file) {
                addConfigFileIfMatch(file, out);
                return true;
            }
        });
    }

    private static void addConfigFileIfMatch(@NotNull VirtualFile file, @NotNull Set<VirtualFile> out) {
        if (file.isDirectory()) {
            return;
        }
        if (!isBootConfigFile(file.getName())) {
            return;
        }
        String path = file.getPath().replace('\\', '/');
        if (path.contains("/target/") || path.contains("/build/") || path.contains("/out/")) {
            return;
        }
        out.add(file);
    }

    private static boolean isBootConfigFile(@NotNull String fileName) {
        String lower = fileName.toLowerCase();
        if (!lower.endsWith(".yml") && !lower.endsWith(".yaml") && !lower.endsWith(".properties")) {
            return false;
        }
        if (lower.startsWith("application")) {
            return true;
        }
        return lower.startsWith("bootstrap");
    }

    @NotNull
    public static Collection<VirtualFile> collectForScope(@NotNull Module module, @NotNull Project project) {
        Set<VirtualFile> merged = new HashSet<VirtualFile>();
        merged.addAll(collectForModule(module));
        merged.addAll(collectForProject(project));
        return new ArrayList<VirtualFile>(merged);
    }
}