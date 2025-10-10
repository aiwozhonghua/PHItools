package com.zyy.view.flow;

import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

/**
 * 用于展示某一类模块的面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/18
 */
public class ModuleCategoryPanel extends JPanel {

    private boolean expanded = true;
    private final Icon expandedIcon, collapsedIcon;
    private final JButton titleButton;
    private final JPanel contentPanel;

    private final String categoryName;

    //每个模块列表的最大宽度，因为如果不设置宽度，模块列表面板不会自动换行
    public static final int MAX_WIDTH = ModuleItemView.WIDTH * 4 + 5 * 4;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param categoryName   {@link String}
     * @param moduleInfoList {@link List}<{@link ModuleInfo}>
     */
    public ModuleCategoryPanel(String categoryName, List<ModuleInfo> moduleInfoList) {
        this.categoryName = categoryName;

        this.setLayout(new BorderLayout());
        expandedIcon = UIManager.getIcon("Tree.expandedIcon");
        collapsedIcon = UIManager.getIcon("Tree.collapsedIcon");
        titleButton = new JButton(Application.getString(categoryName), expandedIcon);
        titleButton.setBorder(BorderFactory.createEmptyBorder(3, 1, 3, 1));
        titleButton.setHorizontalAlignment(JButton.LEFT);
        this.add(titleButton, BorderLayout.NORTH);
        contentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        this.add(contentPanel, BorderLayout.CENTER);

        //向模块内容面板中添加各个模块视图
        if (moduleInfoList != null) {
            //设置共需要多少行来展示模块，每四个模块为一列，当除以4没有余数时，则不需要额外新加一行
            int row = moduleInfoList.size() / 4;
            row += moduleInfoList.size() % 4 == 0 ? 0 : 1;
            int height = (ModuleItemView.HEIGHT + 5) * row;
            contentPanel.setPreferredSize(new Dimension(MAX_WIDTH, height));
            for (ModuleInfo moduleInfo : moduleInfoList) {
                contentPanel.add(new ModuleItemView(moduleInfo));
            }
        }

        titleButton.addActionListener(_ -> {
            if (expanded) {
                //如果是展开,则关闭
                expanded = false;
                contentPanel.setVisible(false);
                titleButton.setIcon(collapsedIcon);
            } else {
                //如果是折叠，则展开
                expanded = true;
                contentPanel.setVisible(true);
                titleButton.setIcon(expandedIcon);
            }
            //更新组件
            revalidate();
        });
    }

    /**
     * 更新界面语言文本
     */
    public void updateUILanguage() {
        titleButton.setText(Application.getString(categoryName));
    }
}
