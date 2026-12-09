package com.idea.springboot.smartjump.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * @author jame
 * @date 2026/12/08
 * @desc 微信赞赏对话框
 */
public class DonateDialog extends DialogWrapper {

    public DonateDialog(@Nullable Project project) {
        super(project);
        setTitle("微信赞赏 · Spring Boot Smart Jump");
        setResizable(true);
        init();
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        JPanel panel = DonateQrSupport.createDonatePanel();
        JPanel actions = new JPanel();
        javax.swing.JButton openBrowser = new javax.swing.JButton("在浏览器中打开二维码");
        openBrowser.addActionListener(e -> DonateQrSupport.openDonateImageInBrowser());
        actions.add(openBrowser);
        JPanel root = new JPanel();
        root.setLayout(new javax.swing.BoxLayout(root, javax.swing.BoxLayout.Y_AXIS));
        root.add(panel);
        root.add(actions);
        return root;
    }
}