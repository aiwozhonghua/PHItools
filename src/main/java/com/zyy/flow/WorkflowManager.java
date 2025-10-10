package com.zyy.flow;

import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;

import java.io.File;
import java.util.List;

/**
 * 工作流程管理类，封装了与工作流相关的操作
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/27
 */
public class WorkflowManager {

    private static final WorkflowManager instance = new WorkflowManager();

    private Workflow workFlow;
    private String workDir;


    /**
     * 私有构造方法，不允许外部创建此类实例对象
     */
    private WorkflowManager() {

    }

    /**
     * 单例模式，获取此类唯一实例对象
     *
     * @return {@link WorkflowManager}
     */
    public static WorkflowManager getInstance() {
        return instance;
    }

    //创建当前工作流程的工作目录，保证每次运行都是在不同的文件夹中，防止覆盖
    private void createCurrentWorkDir() {
        this.workDir = Application.workDirPath + File.separator + StringUtils.dateString();
    }

    /**
     * 运行工作流，要进行准备工作，设置工作目录等
     *
     * @param listener {@link WorkFlowListener}
     */
    public void runWorkFlow(WorkFlowListener listener) {
        createCurrentWorkDir();

        this.workFlow.addWorkFlowListener(listener);
        this.workFlow.start();
    }

    /**
     * 当前工作流是否在运行
     *
     * @return boolean
     */
    public boolean isRunning() {
        if (this.workFlow == null) {
            return false;
        }
        return this.workFlow.isRunning();
    }

    /**
     * 停止工作流的运行
     */
    public void stop() {
        if (this.workFlow != null) {
            this.workFlow.stop();
        }
    }

    public void setWorkFlow(Workflow workFlow) {
        this.workFlow = workFlow;
    }

    public Workflow getWorkFlow() {
        return workFlow;
    }

    public String getWorkDir() {
        return workDir;
    }

    /**
     * 工作流中模块的排列是先按照层级，再按照顺讯排列的，该方法用于获取一个指定的模块具体在工作流中的索引位置
     * @param modulesList {@link List}<{@link List}<{@link WorkModule}>>
     * @param module {@link WorkModule}
     * @return 第一个数字为层级，第二个数字为层里面的顺序 {@link String}
     */
    public String getIndexOfModuleInWorkflow(List<List<WorkModule>> modulesList, WorkModule module){
        for (int i = 0; i < modulesList.size(); i++) {
            List<WorkModule> moduleList = modulesList.get(i);
            for (int j = 0; j < moduleList.size(); j++) {
                WorkModule module1 = moduleList.get(j);
                if (module == module1) {
                    //如果找到了
                    return i+","+j;
                }
            }
        }
        return "";
    }
}
