package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.navigation.ConfigKeyNavigationService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiPolyVariantReferenceBase;
import com.intellij.psi.ResolveResult;
import com.intellij.psi.PsiElementResolveResult;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

/**
 * @author jame
 * @date 2026/12/07
 * @desc Java 绑定点跳转到配置文件键
 */
public class JavaToConfigPsiReference extends PsiPolyVariantReferenceBase<PsiElement> {

    private final String canonicalKey;

    public JavaToConfigPsiReference(@NotNull PsiElement element, @NotNull TextRange range, @NotNull String canonicalKey) {
        super(element, range, false);
        this.canonicalKey = canonicalKey;
    }

    @NotNull
    @Override
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        Project project = getElement().getProject();
        if (project.isDisposed()) {
            return ResolveResult.EMPTY_ARRAY;
        }
        PsiElement[] targets = ConfigKeyNavigationService.findConfigTargetsForKey(project, getElement(), canonicalKey);
        if (targets.length == 0) {
            return ResolveResult.EMPTY_ARRAY;
        }
        return asResults(Arrays.asList(targets));
    }

    @NotNull
    private static ResolveResult[] asResults(@NotNull java.util.Collection<PsiElement> targets) {
        if (targets.isEmpty()) {
            return ResolveResult.EMPTY_ARRAY;
        }
        ResolveResult[] results = new ResolveResult[targets.size()];
        int i = 0;
        for (PsiElement target : targets) {
            results[i++] = new PsiElementResolveResult(target);
        }
        return results;
    }
}