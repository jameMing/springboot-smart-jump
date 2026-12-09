package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.binding.PropertyPath;
import com.idea.springboot.smartjump.extract.PropertiesPropertyPathExtractor;
import com.idea.springboot.smartjump.util.PsiReferenceAnchorUtil;
import com.intellij.lang.properties.psi.Property;
import com.intellij.lang.properties.psi.impl.PropertyKeyImpl;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceContributor;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.PsiReferenceRegistrar;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

/**
 * @author jame
 * @date 2026/12/07
 * @desc Properties 配置键引用注册
 */
public class PropertiesConfigReferenceContributor extends PsiReferenceContributor {

    @Override
    public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(Property.class), new PropertiesKeyReferenceProvider());
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(PropertyKeyImpl.class), new PropertiesKeyReferenceProvider());
    }

    private static final class PropertiesKeyReferenceProvider extends PsiReferenceProvider {

        @NotNull
        @Override
        public PsiReference[] getReferencesByElement(
                @NotNull PsiElement element,
                @NotNull ProcessingContext context) {
            PropertyPath path = PropertiesPropertyPathExtractor.fromElement(element);
            if (path == null || path.getCanonicalKey().isEmpty()) {
                return PsiReference.EMPTY_ARRAY;
            }
            PsiElement host = resolveReferenceHost(element);
            if (host == null) {
                return PsiReference.EMPTY_ARRAY;
            }
            PsiReferenceAnchorUtil.ReferenceAnchor anchor = PsiReferenceAnchorUtil.anchorPropertiesConfigKey(host);
            if (anchor == null || !anchor.getHost().equals(host)) {
                return PsiReference.EMPTY_ARRAY;
            }
            return new PsiReference[]{
                    new ConfigToJavaPsiReference(anchor.getHost(), anchor.getRangeInHost(), path.getCanonicalKey())
            };
        }

        @org.jetbrains.annotations.Nullable
        private static PsiElement resolveReferenceHost(@NotNull PsiElement element) {
            if (element instanceof Property) {
                return element;
            }
            if (element instanceof PropertyKeyImpl) {
                return element;
            }
            return null;
        }
    }
}