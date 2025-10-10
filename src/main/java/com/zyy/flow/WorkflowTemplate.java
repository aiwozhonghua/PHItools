package com.zyy.flow;

import com.zyy.view.module.ArrowTemplate;
import com.zyy.view.module.ModuleTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作流模板，封装了一个设计好的工作流信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 8:49
 */
public class WorkflowTemplate {
    private String name;
    private String description;

    private final List<ModuleTemplate> moduleTemplateList = new ArrayList<>();
    private final List<ArrowTemplate> arrowTemplateList = new ArrayList<>();

    /**
     * 构造方法，创建此类实例对象
     */
    public WorkflowTemplate(){

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ModuleTemplate> getModuleTemplateList() {
        return moduleTemplateList;
    }

    public List<ArrowTemplate> getArrowTemplateList() {
        return arrowTemplateList;
    }
}
