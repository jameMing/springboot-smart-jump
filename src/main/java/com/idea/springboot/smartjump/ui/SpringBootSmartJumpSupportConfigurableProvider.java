package com.idea.springboot.smartjump.ui;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurableProvider;
import org.jetbrains.annotations.Nullable;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 延迟创建赞赏与支持设置页
 */
public class SpringBootSmartJumpSupportConfigurableProvider extends ConfigurableProvider {

    @Override
    public boolean canCreateConfigurable() {
        return true;
    }

    @Nullable
    @Override
    public Configurable createConfigurable() {
        return new SpringBootSmartJumpSupportConfigurable();
    }
}