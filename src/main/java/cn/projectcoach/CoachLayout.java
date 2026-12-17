/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public final class CoachLayout {
    private CoachLayout() {
    }

    public static JComponent build(JComponent jComponent, JTextArea jTextArea, JButton jButton, JButton jButton2, JButton jButton3, JButton jButton4, JButton jButton5, JButton jButton6, JButton jButton7, JButton jButton8, JButton ... jButtonArray) {
        JPanel jPanel = new JPanel(new BorderLayout(0, 12));
        jPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel jPanel2 = new JPanel(new BorderLayout(0, 4));
        JLabel jLabel = new JLabel("Project Coach");
        jLabel.setFont(jLabel.getFont().deriveFont(1, jLabel.getFont().getSize2D() + 5.0f));
        jPanel2.add((Component)jLabel, "North");
        jPanel2.add((Component)new JLabel("\u4ece\u4ee3\u7801\u6846\u67b6\u5f00\u59cb \u00b7 \u7528\u6d4b\u8bd5\u9a8c\u8bc1"), "South");
        JPanel jPanel3 = new JPanel(new BorderLayout(0, 14));
        jPanel3.add((Component)jPanel2, "North");
        jPanel3.add((Component)jComponent, "Center");
        JPanel jPanel4 = new JPanel(new GridLayout(0, 1, 0, 6));
        jButton.setText("\u751f\u6210\u4ee3\u7801\u6846\u67b6 \u2192");
        jButton2.setText("\u5728\u7f16\u8f91\u5668\u67e5\u770b\u53c2\u8003\u7b54\u6848");
        jButton.setToolTipText("\u751f\u6210\u771f\u5b9e\u6e90\u7801\uff0c\u5951\u7ea6\u5c31\u5728\u6e90\u7801\u6ce8\u91ca\u4e2d\uff1b\u4e0d\u4f1a\u8986\u76d6\u4e1a\u52a1\u6587\u4ef6");
        jButton2.setToolTipText("\u5728 IDEA \u4e3b\u7f16\u8f91\u533a\u6253\u5f00\u7b54\u6848\uff0c\u5305\u542b\u5b9e\u73b0\u89e3\u91ca\u4e0e\u6ce8\u91ca");
        jPanel4.add(jButton);
        for (JButton jComponent22 : jButtonArray) {
            jPanel4.add(jComponent22);
        }
        jPanel4.add(jButton2);
        jPanel3.add((Component)jPanel4, "South");
        jPanel.add((Component)jPanel3, "North");
        jTextArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        jTextArea.setFont(UIManager.getFont("Label.font"));
        JScrollPane jScrollPane = new JScrollPane(jTextArea);
        jScrollPane.setBorder(BorderFactory.createTitledBorder("\u4efb\u52a1\u9884\u89c8 / \u64cd\u4f5c\u7ed3\u679c"));
        jScrollPane.setMinimumSize(new Dimension(120, 100));
        jPanel.add((Component)jScrollPane, "Center");
        JPanel jPanel5 = new JPanel(new GridLayout(0, 1, 0, 6));
        jPanel5.setBorder(BorderFactory.createTitledBorder("\u9a8c\u8bc1\u4e0e\u8bb0\u5f55"));
        jPanel5.add(jButton3);
        jPanel5.add(jButton4);
        jPanel5.add(jButton5);
        jPanel.add((Component)jPanel5, "South");
        JPanel jPanel6 = new JPanel(new BorderLayout(0, 12));
        jPanel6.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel jPanel7 = new JPanel(new GridLayout(0, 1, 0, 10));
        jPanel7.add(new JLabel("\u73af\u5883\u4e0e\u8f85\u52a9\u64cd\u4f5c"));
        jPanel7.add(jButton6);
        jPanel7.add(jButton8);
        jPanel7.add(new JSeparator());
        jPanel7.add(new JLabel("\u6587\u4ef6\u7ba1\u7406 \u00b7 \u5220\u9664\u524d\u8bf7\u5907\u4efd"));
        jPanel7.add(jButton7);
        jPanel6.add((Component)jPanel7, "North");
        JTextArea jTextArea2 = new JTextArea("\u73af\u5883\u68c0\u6d4b\u53ea\u68c0\u67e5\u5de5\u5177\u5b58\u5728\u6027\u3002\n\nAI \u8bc4\u5ba1\u9700\u786e\u8ba4\u53d1\u9001\u5185\u5bb9\u3002\n\n\u6e05\u7406\u4ec5\u5904\u7406\u53ef\u8bc6\u522b\u7ec3\u4e60\u76ee\u5f55\uff0c\u672a\u77e5\u6587\u4ef6\u4f1a\u4fdd\u7559\u3002\n\n\u7b54\u6848\u59cb\u7ec8\u5728\u4e3b\u7f16\u8f91\u533a\u6253\u5f00\u3002");
        jTextArea2.setEditable(false);
        jTextArea2.setLineWrap(true);
        jTextArea2.setWrapStyleWord(true);
        jTextArea2.setOpaque(false);
        jTextArea2.setFont(UIManager.getFont("Label.font"));
        jPanel6.add((Component)jTextArea2, "Center");
        JTabbedPane jTabbedPane = new JTabbedPane();
        jTabbedPane.addTab("\u7ec3\u4e60", jPanel);
        jTabbedPane.addTab("\u5de5\u5177", jPanel6);
        return jTabbedPane;
    }

    public static void field(JPanel jPanel, String string, JComponent jComponent) {
        JPanel jPanel2 = new JPanel(new BorderLayout(8, 0));
        JLabel jLabel = new JLabel(string);
        jLabel.setLabelFor(jComponent);
        jLabel.setPreferredSize(new Dimension(52, 24));
        jPanel2.add((Component)jLabel, "West");
        jPanel2.add((Component)jComponent, "Center");
        jPanel.add(jPanel2);
        jComponent.setToolTipText(string);
    }
}

