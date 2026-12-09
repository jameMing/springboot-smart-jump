package com.idea.springboot.smartjump.reference;

import com.idea.springboot.smartjump.binding.PropertyPath;
import com.idea.springboot.smartjump.extract.YamlPropertyPathExtractor;
import com.idea.springboot.smartjump.util.PsiReferenceAnchorUtil;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceContributor;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.PsiReferenceRegistrar;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.yaml.psi.YAMLKeyValue;
import org.jetbrains.yaml.psi.impl.YAMLScalarImpl;

/**
 * @author jame
 * @date 2026/12/07
 * @desc YAML 配置键引用注册
 */
public class YamlConfigReferenceContributor extends PsiReferenceContributor {

    @Override
    public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(YAMLKeyValue.class), new ConfigKeyReferenceProvider());
        registrar.registerReferenceProvider(PlatformPatterns.psiElement(YAMLScalarImpl.class), new ConfigKeyReferenceProvider());
    }

    private static final class ConfigKeyReferenceProvider extends PsiReferenceProvider {

        @NotNull
        @Override
        public PsiReference[] getReferencesByElement(
                @NotNull PsiElement element,
                @NotNull ProcessingContext context) {
            if (element instanceof YAMLScalarImpl && isYamlValueScalar((YAMLScalarImpl) element)) {
                return PsiReference.EMPTY_ARRAY;
            }
            PropertyPath path = YamlPropertyPathExtractor.fromElement(element);
            if (path == null || path.getCanonicalKey().isEmpty()) {
                return PsiReference.EMPTY_ARRAY;
            }
            PsiReferenceAnchorUtil.ReferenceAnchor anchor = PsiReferenceAnchorUtil.anchorYamlConfigKey(element);
            if (anchor == null) {
                return PsiReference.EMPTY_ARRAY;
            }
            if (!anchor.getHost().equals(element)) {
                return PsiReference.EMPTY_ARRAY;
            }
            return new PsiReference[]{
                    new ConfigToJavaPsiReference(anchor.getHost(), anchor.getRangeInHost(), path.getCanonicalKey())
            };
        }

        private static boolean isYamlValueScalar(@NotNull YAMLScalarImpl scalar) {
            PsiElement parent = scalar.getParent();
            if (!(parent instanceof YAMLKeyValue)) {
                return false;
            }
            YAMLKeyValue keyValue = (YAMLKeyValue) parent;
            PsiElement value = keyValue.getValue();
            if (value == null) {
                return false;
            }
            return scalar.equals(value) || PsiTreeUtil.isAncestor(value, scalar, false);
        }
    }
}