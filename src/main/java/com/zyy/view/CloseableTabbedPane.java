package com.zyy.view;


import com.zyy.view.renderer.Theme;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 具有可关闭按钮标签的TabbedPane，其中第一个标签不能被关闭，其他的都具有关闭按钮
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/4 11:48
 */
public class CloseableTabbedPane extends JTabbedPane {

    /**
     * 构造方法，默认创建标签位于顶部，<br/>
     * 当标签页过多时，滚动显示标签的方式
     */
    public CloseableTabbedPane() {
        super(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        this.setBorder(BorderFactory.createLineBorder(Theme.minorBackground));
    }

    @Override
    public void insertTab(String title, Icon icon, Component component, String tip, int index) {
        super.insertTab(title, icon, component, tip, index);
        int tabCount = getTabCount();
        if (tabCount > 1) {
            // 添加关闭按钮到最后一个标签上
            JLabel label = new JLabel(title, icon, SwingConstants.LEADING);
            // 留出空间放关闭按钮
            label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            // 添加关闭按钮
            JButton button = new JButton(UIManager.getIcon("TabbedPane.closeIcon"));
            button.setContentAreaFilled(false);
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setFocusPainted(false);
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int tabIndex = getTabCount() - 1; // 关闭最后一个标签
                    if (tabIndex >= 0) {
                        removeTabAt(tabIndex);
                    }
                }
            });
            //将label和按钮放到JPanel中，然后将panel设置为指定索引的标签
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(button, BorderLayout.EAST);
            panel.add(label, BorderLayout.CENTER);
            panel.setOpaque(false);
            setTabComponentAt(index, panel);
        }
    }
}
