package com.zyy.view;

import com.zyy.flow.Workflow;
import com.zyy.flow.WorkFlowListener;
import com.zyy.flow.WorkflowManager;
import com.zyy.flow.WorkModule;
import com.zyy.utils.Application;
import com.zyy.view.flow.WorkflowTemplateListPanel;
import com.zyy.view.module.ModuleComponent;
import com.zyy.view.flow.ModuleListPanel;
import com.zyy.view.flow.WorkFlowPanel;
import com.zyy.view.renderer.ThemeLeftFixedSplitPanel;
import com.zyy.view.renderer.ThemeRightFixedSplitPanel;
import org.apache.commons.exec.ExecuteException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 工作流面板，用于组建分析流程并进行分析的面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/7
 */
public class WorkSpacePanel extends ThemeLeftFixedSplitPanel {

    private final SystemMonitorPanel monitorPanel;
    private final ResultFileSetPanel resultPanel;
    private final ModuleListPanel moduleListPanel;
    private final JScrollPane moduleListScrollPane;
    private final WorkflowTemplateListPanel templateListPanel;
    private final WorkFlowPanel workFlowPanel;

    /**
     * 构造方法，创建此类实例对象
     */
    public WorkSpacePanel() {
        resultPanel = new ResultFileSetPanel();
        monitorPanel = new SystemMonitorPanel();
        moduleListPanel = new ModuleListPanel();
        moduleListScrollPane = new JScrollPane(moduleListPanel);
        moduleListScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        moduleListScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        moduleListScrollPane.getHorizontalScrollBar().setUnitIncrement(15);
        moduleListScrollPane.getVerticalScrollBar().setUnitIncrement(15);
        templateListPanel = new WorkflowTemplateListPanel();
        workFlowPanel = new WorkFlowPanel();
        JScrollPane workFlowPanelScrollPane = new JScrollPane(workFlowPanel);
        workFlowPanelScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        workFlowPanelScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        workFlowPanelScrollPane.getHorizontalScrollBar().setUnitIncrement(15);
        workFlowPanelScrollPane.getVerticalScrollBar().setUnitIncrement(15);

        setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        ThemeRightFixedSplitPanel leftSplitPanel = new ThemeRightFixedSplitPanel();
        ThemeRightFixedSplitPanel centerSplitPanel = new ThemeRightFixedSplitPanel();
        JSplitPane rightSplitPanel = new ThemeRightFixedSplitPanel();

        //分别设置左右面板
        setLeftPanel(leftSplitPanel);
        setRightPanel(rightSplitPanel);

        //中间面板
        centerSplitPanel.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        centerSplitPanel.setLeftComponent(workFlowPanelScrollPane);
        centerSplitPanel.setRightComponent(rightSplitPanel);
        centerSplitPanel.setDividerLocation(0.66f);
        leftSplitPanel.setI(2);

        this.setLeftComponent(leftSplitPanel);
        this.setRightComponent(centerSplitPanel);
        setDividerLocation(0.25f);
    }

    //设置左面板
    private void setLeftPanel(JSplitPane splitPanel) {
        splitPanel.setOrientation(JSplitPane.VERTICAL_SPLIT);
        splitPanel.setTopComponent(moduleListScrollPane);
        splitPanel.setBottomComponent(templateListPanel);
        splitPanel.setDividerLocation(0.65f);
    }

    //设置右面板
    private void setRightPanel(JSplitPane splitPanel) {
        splitPanel.setOrientation(JSplitPane.VERTICAL_SPLIT);
        splitPanel.setTopComponent(resultPanel);
        splitPanel.setBottomComponent(monitorPanel);
        splitPanel.setDividerLocation(0.65f);
    }

    /**
     * 更细界面的语言文本
     */
    public void updateUILanguage() {
        monitorPanel.updateUILanguage();
        resultPanel.updateUILanguage();
        moduleListPanel.updateUILanguage();
        templateListPanel.updateUILanguage();
        workFlowPanel.updateUILanguage();
    }

    /**
     * 重置工作流面板中的工作流状态
     */
    public void resetWorkFlow() {
        if (WorkflowManager.getInstance().isRunning()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("workspace.resetFlow.error"));
            return;
        }
        int option = JOptionPane.showConfirmDialog(this,
                Application.getString("workspace.resetFlow.prompt"));
        if (option == JOptionPane.OK_OPTION) {
            //如果确定重置
            workFlowPanel.resetModulesInfo();
        }
    }

    /**
     * 返回创建的工作流
     *
     * @return {@link Workflow}
     */
    public boolean runWorkFlow() {
        //创建工作流程
        Workflow workFlow = workFlowPanel.createWorkFlow();
        if (workFlow == null) {
            return false;
        }
        //展示工作信息输出窗口
        ConsoleFrame.showConsole();

        System.out.println(Application.getString("workspace.run.launch"));
        WorkflowManager.getInstance().setWorkFlow(workFlow);
        //3.成功设置后，开始运行
        WorkflowManager.getInstance().runWorkFlow(new WorkFlowListener() {
            @Override
            public void workFlowStarted() {
                System.out.println(Application.getString("workspace.run.start"));
                //将结果集面板清空，准备接收这次的分析结果
                resultPanel.clearResultList();
            }

            @Override
            public void workFlowCompleted(Map<String, List<String>> resultMap) {
                //结束了一次工作流程，将结果进行展示
                System.out.println(Application.getString("workspace.run.batch.over"));
                if (resultMap != null) {
                    for (String key : resultMap.keySet()) {
                        resultPanel.addResultList(key, resultMap.get(key));
                    }
                }
            }

            @Override
            public void workFlowException(Exception e) {
                System.err.println(Application.getString("workspace.run.exception"));
            }

            @Override
            public void workFlowAbandon() {
                System.out.println(Application.getString("workspace.run.abandon"));
            }

            @Override
            public void moduleRunning(WorkModule module) {
                System.out.println(Application.getString("workspace.run.module") +
                        module.getModuleInfo().getName() +
                        Application.getString("workspace.run.moduleRunning"));
                workFlowPanel.updateModuleStatus(module, ModuleComponent.ModuleStatus.running);
            }

            @Override
            public void moduleCompleted(WorkModule module) {
                System.out.println(Application.getString("workspace.run.module") +
                        module.getModuleInfo().getName() +
                        Application.getString("workspace.run.moduleCompleted"));
                workFlowPanel.updateModuleStatus(module, ModuleComponent.ModuleStatus.completed);
            }

            @Override
            public void moduleFailed(WorkModule module, ExecuteException e) {
                System.err.println(Application.getString("workspace.run.module") +
                        module.getModuleInfo().getName() +
                        Application.getString("workspace.run.moduleFailed") +
                        e.getLocalizedMessage());
                workFlowPanel.updateModuleStatus(module, ModuleComponent.ModuleStatus.error);
            }

            @Override
            public void moduleException(WorkModule module, IOException e) {
                System.out.println(Application.getString("workspace.run.module") +
                        module.getModuleInfo().getName() +
                        Application.getString("workspace.run.moduleException") +
                        e.getLocalizedMessage());
                workFlowPanel.updateModuleStatus(module, ModuleComponent.ModuleStatus.error);
            }

            @Override
            public void batchFlowStarted() {
                //当开始一次工作流程时，先把所有模块的运行时状态重置
                workFlowPanel.resetModulesRuntimeStatus();
            }
        });
        return true;
    }

    /**
     * 保存工作流
     */
    public void saveWorkflow() {
        workFlowPanel.saveWorkFlow();
    }

    /**
     * 当面板被销毁时，将相关组件也销毁处理
     */
    public void disposePanel() {
        if (monitorPanel != null) {
            monitorPanel.disposePanel();
        }
        if (workFlowPanel != null) {
            workFlowPanel.disposePanel();
        }
    }
}
