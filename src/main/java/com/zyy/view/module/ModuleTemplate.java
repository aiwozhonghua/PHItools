package com.zyy.view.module;

import com.zyy.flow.Parameter;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作模块组件的模板类，封装了一个模块组件的基本信息，利用这些信息可以还原一个模块组价对象
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 14:58
 */
public class ModuleTemplate {
    private String moduleName;
    private int x, y;
    private int index;
    private List<Parameter> parameterList = new ArrayList<>();

    /**
     * 构造方法
     */
    public ModuleTemplate(){

    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public List<Parameter> getParameterList() {
        return parameterList;
    }

    public void setParameterList(List<Parameter> parameterList) {
        this.parameterList = parameterList;
    }
}
