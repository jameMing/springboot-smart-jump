package com.idea.springboot.smartjump.ui;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Dimension;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 插件支持与微信赞赏展示页（设置内可搜索）
 */
public class SpringBootSmartJumpSupportConfigurable implements Configurable {

    private JPanel rootPanel;

    @Override
    public @NlsContexts.ConfigurableName String getDisplayName() {
        return "Spring Boot 配置跳转（赞赏与支持）";
    }

    @Nullable
    @Override
    public String getHelpTopic() {
        return null;
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        rootPanel = new JPanel();
        rootPanel.setLayout(new BoxLayout(rootPanel, BoxLayout.Y_AXIS));
        rootPanel.setBorder(JBUI.Borders.empty(12));

        JBLabel intro = new JBLabel(
                "<html><body style='width:420px'>"
                        + "<p>创作不易，插件持续维护需要业余时间。</p>"
                        + "<p><b>有条件的欢迎支持一发（一分也是爱）</b>；如需 <b>定制软件 / 企业插件 / 二次开发</b>，欢迎联系。</p>"
                        + "<p>开发者：<b>Jame</b>　联系 QQ：<b>329244119</b></p>"
                        + "<p>使用：配置<b>键名</b>或 Java <b>字段名</b>、<code>@Value</code> 字符串上 <b>Ctrl+B</b>；"
                        + "Java→配置时在候选里选「配置键」。</p>"
                        + "</body></html>");
        intro.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        rootPanel.add(intro);
        rootPanel.add(Box.createVerticalStrut(12));

        JPanel donatePanel = DonateQrSupport.createDonatePanel();
        donatePanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        rootPanel.add(donatePanel);
        rootPanel.add(Box.createVerticalStrut(12));

        JButton browserButton = new JButton("在浏览器中打开赞赏二维码");
        browserButton.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        browserButton.addActionListener(e -> DonateQrSupport.openDonateImageInBrowser());
        rootPanel.add(browserButton);

        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(rootPanel);
        JBScrollPane scrollPane = new JBScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(500, 560));
        return scrollPane;
    }

    @Override
    public boolean isModified() {
        return false;
    }

    @Override
    public void apply() throws ConfigurationException {
        // 只读展示页
    }
}