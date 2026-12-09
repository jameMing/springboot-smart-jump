package com.idea.springboot.smartjump.extract;

import com.idea.springboot.smartjump.binding.PropertyPath;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.yaml.psi.YAMLKeyValue;

/**
 * @author jame
 * @date 2026/12/08
 * @desc YAML 配置键路径提取集成测试
 */
public class YamlPropertyPathExtractorTest extends BasePlatformTestCase {

    private static final String SAMPLE_YAML =
            "edp:\n"
                    + "  gisp:\n"
                    + "    maintenance:\n"
                    + "      station-message:\n"
                    + "        enabled: true\n"
                    + "      schedule:\n"
                    + "        state-cron: \"0 0 1 * * ?\"\n";

    public void testPathFromNestedKeyValueNode() {
        YAMLKeyValue enabledKeyValue = findKeyValueByLastSegment("enabled");
        PropertyPath path = YamlPropertyPathExtractor.fromElement(enabledKeyValue);
        assertNotNull(path);
        assertEquals("edp.gisp.maintenance.station-message.enabled", path.getCanonicalKey());
    }

    public void testPathFromKeyScalar() {
        YAMLKeyValue enabledKeyValue = findKeyValueByLastSegment("enabled");
        PsiElement key = enabledKeyValue.getKey();
        assertNotNull(key);
        PropertyPath path = YamlPropertyPathExtractor.fromElement(key);
        assertNotNull(path);
        assertEquals("edp.gisp.maintenance.station-message.enabled", path.getCanonicalKey());
    }

    public void testPathFromDeepKebabKey() {
        YAMLKeyValue stateCronKeyValue = findKeyValueByLastSegment("state-cron");
        PropertyPath path = YamlPropertyPathExtractor.fromElement(stateCronKeyValue);
        assertNotNull(path);
        assertEquals("edp.gisp.maintenance.schedule.state-cron", path.getCanonicalKey());
    }

    public void testValueSideReturnsNull() {
        YAMLKeyValue enabledKeyValue = findKeyValueByLastSegment("enabled");
        PsiElement value = enabledKeyValue.getValue();
        assertNotNull(value);
        assertNull(YamlPropertyPathExtractor.fromElement(value));
    }

    private YAMLKeyValue findKeyValueByLastSegment(@NotNull String lastSegment) {
        myFixture.configureByText("application.yml", SAMPLE_YAML);
        PsiFile file = myFixture.getFile();
        YAMLKeyValue match = null;
        for (YAMLKeyValue keyValue : PsiTreeUtil.findChildrenOfType(file, YAMLKeyValue.class)) {
            String keyText = keyValue.getKeyText();
            if (lastSegment.equals(keyText)) {
                match = keyValue;
            }
        }
        assertNotNull("missing key " + lastSegment, match);
        return match;
    }
}