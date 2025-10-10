package com.zyy.view.flow;

import com.zyy.flow.ModuleCollection;
import com.zyy.flow.WorkflowTemplate;
import com.zyy.utils.Application;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

/**
 * 展示所有工作流模板的面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 11:07
 */
public class WorkflowTemplateListPanel extends JScrollPane {
    private final JPanel contentPanel;
    private final JLabel titleLabel;

    /**
     * 构造方法，创建此类实例对象
     */
    public WorkflowTemplateListPanel(){
        this.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        this.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        this.getHorizontalScrollBar().setUnitIncrement(15);
        this.getVerticalScrollBar().setUnitIncrement(15);

        JPanel rootPanel = new JPanel(new BorderLayout());
        contentPanel = new JPanel(new FlowLayout(FlowLayout.LEADING, 5, 5));

        //init ui
        titleLabel = new JLabel(Application.getString("templatePanel.title"), JLabel.LEFT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(3, 3, 2, 2));
        rootPanel.add(titleLabel, BorderLayout.NORTH);
        rootPanel.add(contentPanel, BorderLayout.CENTER);

        addTemplateItem();

        this.setViewportView(rootPanel);
    }

    /**
     * 更新模块列表
     */
    public void updateTemplateList() {
        //将之前的都清除
        contentPanel.removeAll();
        addTemplateItem();
    }

    //添加各个模板项
    private void addTemplateItem() {
        for (String key : ModuleCollection.templateMap.keySet()) {
            WorkflowTemplate template = ModuleCollection.templateMap.get(key);
            contentPanel.add(new WorkflowTemplateItemView(template));
        }
    }

    /**
     * 更新界面的语言文本
     */
    public void updateUILanguage() {
        titleLabel.setText(Application.getString("templatePanel.title"));
    }
}
