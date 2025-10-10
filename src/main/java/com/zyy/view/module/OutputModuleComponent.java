package com.zyy.view.module;

import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;

import java.awt.Rectangle;
import org.springframework.context.ApplicationContextInitializer;

/**
 * 输出端的可视化组件
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/9 16:57
 */
public class OutputModuleComponent extends WorkModuleComponent{

    /**
     * 构造方法，创建此类实例对象
     *
     * @param x int
     * @param y int
     */
    public OutputModuleComponent(int x, int y) {
        super(x, y);
    }

    /**
     * 由于输出端模块的输入是随连接而动态改变的，因此需要随箭头的创建删除而进行更新
     */
    public void updateModuleIOs(){
        this.inputFocusList.clear();
        this.inputRectangleList.clear();
        this.outputFocusList.clear();
        this.outputRectangleList.clear();
        for (int i = 0; i < workModule.getInputedParameterList().size(); i++) {
            this.inputFocusList.add(false);
            this.inputRectangleList.add(new Rectangle(x, y, ioSize, ioSize));
        }
        for (int i = 0; i < workModule.getOutputedParameterList().size(); i++) {
            this.outputFocusList.add(false);
            this.outputRectangleList.add(new Rectangle(x, y, ioSize, ioSize));
        }
    }

    /**
     * 将指定索引的输入信息删除
     * @param index int
     */
    public void removeOutputByIndex(int index){
        workModule.getInputedParameterList().remove(index);
        workModule.getOutputedParameterList().remove(index);
        updateModuleIOs();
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
        builder.append(Application.getString("outputModule.tip"));
        builder.append("\r\n");
        for (Parameter parameter : workModule.getOutputedParameterList()) {
            builder.append(
                    StringUtils.isEmpty(parameter.getValue()) ?
                    parameter.getDefaultValue() :
                    parameter.getValue());
            builder.append("\r\n");
        }
        return builder.toString();
    }
}
