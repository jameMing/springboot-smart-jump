package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.util.PsiReferenceAnchorUtil;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiIdentifier;
import com.intellij.psi.PsiLiteralExpression;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceContributor;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.PsiReferenceRegistrar;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author jame
 * @date 2026/12/07
 * @desc Java Spring 绑定点反向引用注册
 */
public class JavaConfigReferenceContributor extends PsiReferenceContributor {

    @Override
    public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(PsiField.class), new JavaBindingReferenceProvider());
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(PsiIdentifier.class), new JavaBindingReferenceProvider());
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(PsiLiteralExpression.class), new JavaBindingReferenceProvider());
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(PsiAnnotation.class), new JavaBindingReferenceProvider());
    }

    private static final class JavaBindingReferenceProvider extends PsiReferenceProvider {

        @NotNull
        @Override
        public PsiReference[] getReferencesByElement(
                @NotNull PsiElement element,
                @NotNull ProcessingContext context) {
            List<String> keys = JavaConfigKeyHelper.keysFromJavaElement(element);
            if (keys.isEmpty()) {
                return PsiReference.EMPTY_ARRAY;
            }
            PsiReferenceAnchorUtil.ReferenceAnchor anchor = PsiReferenceAnchorUtil.anchor(element);
            if (anchor == null || !anchor.getHost().equals(element)) {
                return PsiReference.EMPTY_ARRAY;
            }
            List<PsiReference> references = new ArrayList<PsiReference>();
            for (String key : keys) {
                if (key == null || key.isEmpty()) {
                    continue;
                }
                references.add(new JavaToConfigPsiReference(anchor.getHost(), anchor.getRangeInHost(), key));
            }
            return references.toArray(new PsiReference[0]);
        }
    }
}