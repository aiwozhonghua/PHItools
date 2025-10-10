package com.zyy.view.module;

/**
 * 模块组件之间箭头的模板，封装了还原箭头时所需要的信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 15:01
 */
public class ArrowTemplate {
    private int startModuleIndex;
    private int startIndex;
    private int endModuleIndex;
    private int endIndex;

    /**
     * 构造方法
     */
    public ArrowTemplate(){

    }

    public int getStartModuleIndex() {
        return startModuleIndex;
    }

    public void setStartModuleIndex(int startModuleIndex) {
        this.startModuleIndex = startModuleIndex;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public int getEndModuleIndex() {
        return endModuleIndex;
    }

    public void setEndModuleIndex(int endModuleIndex) {
        this.endModuleIndex = endModuleIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }
}
