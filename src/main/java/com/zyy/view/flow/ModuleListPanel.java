package com.zyy.view.flow;

import com.zyy.flow.ModuleCollection;
import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * 展示所有加载到系统的工作模块的列表面板，根据每个类别具有展开和关闭的功能<br/>
 * 并且能够拖拽到工作台中，但里面的模块不能删除或卸载
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/18
 */
public class ModuleListPanel extends JPanel {

    private final JPanel contentPanel;
    private final GridBagLayout gridBagLayout;
    private GridBagConstraints gridBagConstraints;
    private JLabel titleLabel;

    /**
     * 构造方法，用于创建此类实例对象
     */
    public ModuleListPanel() {
        contentPanel = new JPanel();
        gridBagLayout = new GridBagLayout();
        contentPanel.setLayout(gridBagLayout);

        addModuleItemList();
        this.add(contentPanel, BorderLayout.NORTH);
    }

    /**
     * 更新模块列表
     */
    public void updateModuleList() {
        //将之前的都清除
        contentPanel.removeAll();
        gridBagConstraints.gridy = 0;
        addModuleItemList();
    }

    //根据模块集合中的模块信息，创建相应的模块视图组件，并添加到模块列表中
    private void addModuleItemList() {
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.insets = new Insets(2, 1, 2, 1);
        gridBagConstraints.anchor = GridBagConstraints.NORTH;
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1;
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        titleLabel = new JLabel(Application.getString("modulePanel.title"), JLabel.LEFT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(3, 3, 2, 2));
        gridBagLayout.setConstraints(titleLabel, gridBagConstraints);
        contentPanel.add(titleLabel);
        int i = 1;
        for (ModuleInfo.ModuleType type : ModuleInfo.ModuleType.moduleTypeList) {
            //每种类型都初始化为一个面板，这个面板里面包含了该类已加载的所有模块
            ModuleCategoryPanel categoryPanel = new ModuleCategoryPanel(type.getName(), ModuleCollection.categoryModuleMap.get(type.getName()));
            gridBagConstraints.gridy = i;
            gridBagLayout.setConstraints(categoryPanel, gridBagConstraints);
            contentPanel.add(categoryPanel);
            i++;
        }
    }

    /**
     * 更新界面语言文本
     */
    public void updateUILanguage() {
        titleLabel.setText(Application.getString("modulePanel.title"));
        Component[] components = this.contentPanel.getComponents();
        if (components == null) {
            return;
        }
        for (Component component : components) {
            if (component instanceof ModuleCategoryPanel moduleCategoryPanel) {
                moduleCategoryPanel.updateUILanguage();
            }
        }
    }
}
