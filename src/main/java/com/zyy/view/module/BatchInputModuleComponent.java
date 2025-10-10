package com.zyy.view.module;

import com.zyy.flow.BatchInputHeaderModule;
import com.zyy.flow.Parameter;
import com.zyy.utils.Application;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * 批次输入模块组件
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/9 9:25
 */
public class BatchInputModuleComponent extends InputModuleComponent {

    /**
     * 构造方法，创建此类实例对象
     *
     * @param x int
     * @param y int
     */
    public BatchInputModuleComponent(int x, int y) {
        super(x, y);
    }

    /**
     * 设置输出参数集合列表
     *
     * @param parameters {@link List < Parameter >}
     */
    public void setOutputParameter(List<Parameter> parameters) {
        List<Parameter> outputList = this.workModule.getOutputedParameterList();
        outputList.clear();
        outputList.addAll(parameters);
        this.outputFocusList.clear();
        this.outputRectangleList.clear();
        for (int i = 0; i < outputList.size(); i++) {
            this.outputFocusList.add(false);
            this.outputRectangleList.add(new Rectangle(x, y, ioSize, ioSize));
        }
    }

    /**
     * 设置批次输出参数集合列表
     *
     * @param batchParameters {@link List<List>}
     */
    public void setBatchParameter(List<List<Parameter>> batchParameters) {
        List<List<Parameter>> batchParameterList =
                ((BatchInputHeaderModule) (this.workModule)).getBatchParameterList();
        batchParameterList.clear();
        batchParameterList.addAll(batchParameters);
        if (batchParameters.isEmpty()) {
            setOutputParameter(new ArrayList<>());
        } else {
            setOutputParameter(batchParameters.getFirst());
        }
    }

    /**
     * 返回当前模块的提示信息，包括说明，参数设置等
     *
     * @return String
     */
    public String getTipMessage() {
        BatchInputHeaderModule module = (BatchInputHeaderModule) this.workModule;
        StringBuilder builder = new StringBuilder();
        builder.append(workModule.getModuleInfo().getDescription());
        builder.append("\r\n\r\n");

        //添加输出信息
        builder.append(Application.getString("batchInputModule.tip1"));
        builder.append(module.getBatchParameterList().size());
        builder.append(Application.getString("batchInputModule.tip2"));
        builder.append("\r\n");
        for (int i = 0; i < workModule.getOutputedParameterList().size(); i++) {
            Parameter parameter = workModule.getOutputedParameterList().get(i);
            builder.append(Application.getString("batchInputModule.tip3"));
            builder.append(i + 1);
            builder.append(Application.getString("batchInputModule.tip4"));
            builder.append(parameter.getDefaultValue());
            builder.append("\r\n");
        }
        return builder.toString();
    }
}
