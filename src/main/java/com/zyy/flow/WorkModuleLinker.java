package com.zyy.flow;

/**
 * 模块与模块之间的连接器，即箭头，从起始模块的指定输出头指向结束模块的指定输入头
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/5 15:02
 */
public class WorkModuleLinker {

    private WorkModule startModule;
    private WorkModule endModule;
    private int startIndex;
    private int endIndex;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param startModule {@link WorkModule}
     * @param startIndex  int
     * @param endModule   {@link WorkModule}
     * @param endIndex    int
     */
    public WorkModuleLinker(WorkModule startModule, int startIndex,
                            WorkModule endModule, int endIndex) {
        this.startModule = startModule;
        this.startIndex = startIndex;
        this.endModule = endModule;
        this.endIndex = endIndex;
    }

    public WorkModule getStartModule() {
        return startModule;
    }

    public WorkModule getEndModule() {
        return endModule;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setStartModule(WorkModule startModule) {
        this.startModule = startModule;
    }

    public void setEndModule(WorkModule endModule) {
        this.endModule = endModule;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }
}
