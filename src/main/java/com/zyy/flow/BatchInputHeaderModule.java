package com.zyy.flow;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量化的输入头模块，其同样符合工作模块标准，但比较特殊，因为其没有输入，也不需要执行其他程序，
 * 只需要在运行时将指定的要分析的文件路径按照列表逐一传递出去即可
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/9 8:53
 */
public class BatchInputHeaderModule extends InputHeaderModule{
    //输入头的标签，该标签与SystemModules.xml文件中输入头的名称需要一致
    public static final String tag = "BatchInputs";

    private final List<List<Parameter>> batchParameterList = new ArrayList<>();
    private int index = 0;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param moduleInfo {@link ModuleInfo}
     */
    public BatchInputHeaderModule(ModuleInfo moduleInfo) {
        super(moduleInfo);
    }

    /**
     * 判断是否还有下一个要处理的数据文件
     * @return boolean
     */
    public boolean hasNext(){
        return !batchParameterList.isEmpty() && index < batchParameterList.size();
    }

    /**
     * 重置批次的索引为-1
     */
    public void resetBatchIndex() {
        this.index = 0;
    }

    /**
     * 将参数设置为下一个批次
     */
    public void next(){
        this.outputedParameterList.clear();
        this.outputedParameterList.addAll(this.batchParameterList.get(index));
        this.index++;
    }

    /**
     * 获取批次数据列表
     * @return {@link List<List>}
     */
    public List<List<Parameter>> getBatchParameterList(){
        return this.batchParameterList;
    }

}
