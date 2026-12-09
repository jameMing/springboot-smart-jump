package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.service.SpringBindingSearchService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiPolyVariantReferenceBase;
import com.intellij.psi.ResolveResult;
import com.intellij.psi.PsiElementResolveResult;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 配置文件键跳转到 Java 绑定点
 */
public class ConfigToJavaPsiReference extends PsiPolyVariantReferenceBase<PsiElement> {

    private final String canonicalKey;

    public ConfigToJavaPsiReference(@NotNull PsiElement element, @NotNull TextRange range, @NotNull String canonicalKey) {
        super(element, range, false);
        this.canonicalKey = canonicalKey;
    }

    @NotNull
    @Override
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        Project project = getElement().getProject();
        Collection<PsiElement> targets = SpringBindingSearchService.findJavaTargets(project, canonicalKey);
        return asResults(targets);
    }

    @NotNull
    private static ResolveResult[] asResults(@NotNull Collection<PsiElement> targets) {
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