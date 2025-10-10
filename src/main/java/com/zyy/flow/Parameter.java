package com.zyy.flow;

import java.util.Arrays;

/**
 * 各个运行模块的参数类，封装了一个参数的参数名，参数值，参数说明等
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public class Parameter implements Cloneable{
    private String key;
    private String value;
    private String description;
    //是否为标识型参数，若不是标识型，则需要设置具体的参数值
    private boolean flag = false;
    private String defaultValue;
    private String[] selectedValues;
    private boolean selected = false;

    public Parameter() {

    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String[] getSelectedValues() {
        return selectedValues;
    }

    public void setSelectedValues(String[] selectedValues) {
        this.selectedValues = selectedValues;
    }

    /**
     * 该参数是否被选中用于模块的执行
     * @return boolean
     */
    public boolean isSelected() {
        return selected;
    }

    /**
     * 设置该参数是否被选中用于执行
     * @param selected boolean
     */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public Parameter clone() {
        Parameter parameter = null;
        try {
            parameter = (Parameter) super.clone();
        } catch (CloneNotSupportedException e) {
            System.err.println("克隆参数对象时出错："+e.getLocalizedMessage());
        }
        return parameter;
    }

    @Override
    public String toString() {
        return "Parameter{" +
                "key='" + key + '\'' +
                ", value='" + value + '\'' +
                ", description='" + description + '\'' +
                ", flag=" + flag +
                ", defaultValue='" + defaultValue + '\'' +
                ", selectedValues=" + Arrays.toString(selectedValues) +
                ", selected=" + selected +
                '}';
    }
}
