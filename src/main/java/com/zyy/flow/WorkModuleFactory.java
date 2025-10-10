package com.zyy.flow;

import com.zyy.utils.StringUtils;
import com.zyy.view.module.BatchInputModuleComponent;
import com.zyy.view.module.InputModuleComponent;
import com.zyy.view.module.OutputModuleComponent;
import com.zyy.view.module.WorkModuleComponent;

/**
 * 模块工厂
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 14:13
 */
public class WorkModuleFactory {

    private WorkModuleFactory(){

    }

    /**
     * 根据模块名称创建一个工作模块对象
     * @param moduleName {@link String}
     * @return WorkModule {@link WorkModule}
     */
    public static WorkModule createWorkModule(String moduleName){
        ModuleInfo moduleInfo = ModuleCollection.moduleInfos.get(moduleName);
        if (moduleInfo == null) {
            return null;
        }
        WorkModule module;
        switch (moduleName) {
            case InputHeaderModule.tag -> module = new InputHeaderModule(moduleInfo);
            case BatchInputHeaderModule.tag -> module = new BatchInputHeaderModule(moduleInfo);
            case OutputModule.tag -> module = new OutputModule(moduleInfo);
            default -> module = new WorkModule(moduleInfo);
        }
        return module;
    }

    /**
     * 根据模块名称创建一个工作模块对象
     * @param moduleName {@link String}
     * @param x 横坐标 int
     * @param y 纵坐标 int
     * @return WorkModuleComponent {@link WorkModuleComponent}
     */
    public static WorkModuleComponent createWorkModuleComponent(String moduleName, int x, int y){
        WorkModuleComponent component;
        switch (moduleName) {
            case InputHeaderModule.tag -> component = new InputModuleComponent(x, y);
            case BatchInputHeaderModule.tag -> component = new BatchInputModuleComponent(x, y);
            case OutputModule.tag -> component = new OutputModuleComponent(x, y);
            default -> component = new WorkModuleComponent(x, y);
        }
        return component;
    }
}
