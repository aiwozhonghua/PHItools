package com.zyy.view.module;

import com.zyy.flow.Parameter;
import com.zyy.utils.Application;

import com.zyy.utils.Application;
import java.awt.Rectangle;
import java.util.List;

/**
 * 输入模块，该模块比较特殊，作为工作流程的第一个模块，没有输入，只有输出，并且输出最多添加5个
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28
 */
public class InputModuleComponent extends WorkModuleComponent {
    /**
     * 构造方法，创建此类实例对象
     *
     * @param x int
     * @param y int
     */
    public InputModuleComponent(int x, int y) {
        super(x, y);
    }

    /**
     * 设置输出参数集合列表
     * @param parameters {@link List<Parameter>}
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
     * 返回当前模块的提示信息，包括说明，参数设置等
     *
     * @return String
     */
    public String getTipMessage() {
        StringBuilder builder = new StringBuilder();
        builder.append(workModule.getModuleInfo().getDescription());
        builder.append("\r\n\r\n");

        //添加输出信息
        builder.append(Application.getString("inputModule.tip"));
        builder.append("\r\n");
        for (Parameter parameter : workModule.getOutputedParameterList()) {
            builder.append(parameter.getValue());
            builder.append("\r\n");
        }
        return builder.toString();
    }

}
