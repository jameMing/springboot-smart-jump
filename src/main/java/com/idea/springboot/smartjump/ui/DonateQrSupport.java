package com.idea.springboot.smartjump.ui;

import com.intellij.ide.BrowserUtil;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.io.InputStream;
import java.net.URL;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 微信赞赏图加载与说明面板
 */
public final class DonateQrSupport {

    public static final String DONATE_IMAGE_URL =
            "https://raw.githubusercontent.com/jameMing/pay/refs/heads/main/d200831c1929264488f0a9b4e8c0c1da.jpg";

    private static final String DONATE_RESOURCE = "/META-INF/donate-wechat.jpg";

    private DonateQrSupport() {
    }

    public static void openDonateImageInBrowser() {
        BrowserUtil.browse(DONATE_IMAGE_URL);
    }

    @NotNull
    public static JPanel createDonatePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(JBUI.Borders.empty(8));

        JBLabel intro = new JBLabel(
                "<html><body style='width:400px'>"
                        + "<p>创作不易，感谢您的支持（一分也是爱）。</p>"
                        + "<p>开发者：<b>Jame</b>　QQ：<b>329244119</b></p>"
                        + "<p>定制软件 / 企业插件 / 二次开发欢迎联系。</p>"
                        + "</body></html>");
        intro.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        panel.add(intro);
        panel.add(Box.createVerticalStrut(12));

        ImageIcon icon = loadDonateIcon();
        if (icon != null) {
            JBLabel image = new JBLabel(icon, SwingConstants.CENTER);
            image.setAlignmentX(JComponent.CENTER_ALIGNMENT);
            panel.add(image);
        } else {
            JBLabel fallback = new JBLabel(
                    "<html>本地二维码未打包，请<a href='#'>用浏览器打开</a>。（插件包应含 META-INF/donate-wechat.jpg）</html>");
            fallback.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            panel.add(fallback);
        }

        JBLabel caption = new JBLabel("微信赞赏", SwingConstants.CENTER);
        caption.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(8));
        panel.add(caption);
        return panel;
    }

    @Nullable
    public static ImageIcon loadDonateIcon() {
        URL url = DonateQrSupport.class.getResource(DONATE_RESOURCE);
        if (url != null) {
            return new ImageIcon(url);
        }
        InputStream stream = DonateQrSupport.class.getResourceAsStream(DONATE_RESOURCE);
        if (stream == null) {
            return null;
        }
        try {
            return new ImageIcon(readAllBytes(stream));
        } catch (Exception ignored) {
            return null;
        }
    }

    @NotNull
    private static byte[] readAllBytes(@NotNull InputStream inputStream) throws java.io.IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int read;
        while ((read = inputStream.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }
}