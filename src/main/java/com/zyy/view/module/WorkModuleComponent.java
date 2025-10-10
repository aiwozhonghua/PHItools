package com.zyy.view.module;

import com.zyy.flow.ModuleInfo;
import com.zyy.flow.Parameter;
import com.zyy.flow.WorkModule;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.Theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 工作模块的视图组件
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/11
 */
public class WorkModuleComponent extends ModuleComponent {
    protected WorkModule workModule;
    protected final int ioLength = 10;
    protected final int ioSize = 8;
    protected final int bodyHeight = 50;
    //定义两个参数，用于表示该模块被按下时的坐标位置，方便后续的拖拽移动处理
    private int lastX, lastY;
    //标识该模块的输入或输出头是否获得焦点
    protected final List<Boolean> inputFocusList = new ArrayList<>();
    protected final List<Boolean> outputFocusList = new ArrayList<>();

    //用于表示当前模块大小和位置的矩形区域
    private final Rectangle bodyRectangle = new Rectangle();
    protected final List<Rectangle> inputRectangleList = new ArrayList<>();
    protected final List<Rectangle> outputRectangleList = new ArrayList<>();

    /**
     * 构造方法，创建此类实例对象
     *
     * @param x int
     * @param y int
     */
    public WorkModuleComponent(int x, int y) {
        super(x, y);
        this.stroke = new BasicStroke(2);
        this.width = 150;
        this.height = 50 + ioLength + ioSize;
        //设置模块主体的大小
        this.bodyRectangle.width = this.width;
        this.bodyRectangle.height = bodyHeight;
    }

    @Override
    public void paintComponent(Graphics g) {
        if (workModule == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        Color srcColor = g2.getColor();

        //绘制边框
        g2.setStroke(stroke);
        g2.setColor(shadowColor);
        g2.fillRect(x, y, width + 4, bodyHeight + 4);
        g2.setColor(Theme.viewBackground);
        g2.fillRect(x, y, width, bodyHeight);
        g2.setColor(Theme.viewForeground);
        if (!enable) {
            g2.setColor(disableColor);
        } else if (running) {
            g2.setColor(runningColor);
        } else if (completed) {
            g2.setColor(completedColor);
        } else if (error) {
            g2.setColor(Theme.errorColor);
        }
        if (selected || focused) {
            g2.setColor(Theme.viewSelectedBackground);
        }
        g2.drawRect(x, y, width, bodyHeight);

        //绘制模块信息
        drawModuleInfo(g2);

        g2.setColor(srcColor);
    }

    //绘制模块信息
    private void drawModuleInfo(Graphics2D g2) {
        //绘制模块名称
        FontMetrics metrics = g2.getFontMetrics();
        String name = workModule.getModuleInfo().getName();
        Rectangle2D nameRect = metrics.getStringBounds(name, g2);
        g2.drawString(name,
                (int) (x + (width - nameRect.getWidth()) / 2),
                y + bodyHeight / 2);
        //绘制模块输入头
        drawInputPoints(g2);
        //绘制模块输出头
        drawOutputPoints(g2);
    }

    //绘制输入头
    private void drawInputPoints(Graphics2D g2) {
        if (workModule.getInputedParameterList().isEmpty()) {
            return;
        }

        Color c = g2.getColor();

        List<Parameter> inputParas = workModule.getInputedParameterList();
        int fields = width / inputParas.size();
        for (int i = 0; i < inputParas.size(); i++) {
            //设置该输入头有焦点时的颜色
            if (inputFocusList.get(i)) {
                g2.setColor(Theme.viewSelectedBackground);
            } else {
                g2.setColor(c);
            }
            //找到当前输入点的坐标
            int inputX = this.x + fields * i + fields / 2;
            g2.drawLine(inputX, y, inputX, y - ioLength);
            g2.drawOval(inputX - ioSize / 2, y - ioLength - ioSize, ioSize, ioSize);
        }

        g2.setColor(c);
    }

    //绘制输出头
    private void drawOutputPoints(Graphics2D g2) {
        if (workModule.getOutputedParameterList().isEmpty()) {
            return;
        }

        Color c = g2.getColor();

        List<Parameter> outputParas = workModule.getOutputedParameterList();
        int fields = width / outputParas.size();
        for (int i = 0; i < outputParas.size(); i++) {
            //设置该输出头有焦点时的颜色
            if (outputFocusList.get(i)) {
                g2.setColor(Theme.viewSelectedBackground);
            } else {
                g2.setColor(c);
            }
            //找到当前输出点的坐标
            int outputX = this.x + fields * i + fields / 2;
            g2.drawLine(outputX, y + bodyHeight, outputX, y + bodyHeight + 10);
            g2.drawOval(outputX - ioSize / 2, y + bodyHeight + ioLength, ioSize, ioSize);
        }

        g2.setColor(c);
    }

    public int getLastX() {
        return lastX;
    }

    public void setLastX(int lastX) {
        this.lastX = lastX;
    }

    public int getLastY() {
        return lastY;
    }

    public void setLastY(int lastY) {
        this.lastY = lastY;
    }

    @Override
    public Rectangle getRectangle() {
        this.bodyRectangle.x = this.x;
        this.bodyRectangle.y = this.y;
        return this.bodyRectangle;
    }

    /**
     * 返回指定输入头的位置
     *
     * @param index int
     * @return {@link Point}
     */
    public Point getInputPointByIndex(int index) {
        List<Parameter> inputParas = workModule.getInputedParameterList();
        int fields = this.width / inputParas.size();
        int inputX = this.x + fields * index + fields / 2;
        int inputY = this.y - this.ioLength - this.ioSize / 2;
        return new Point(inputX, inputY);
    }

    /**
     * 检查Point是否在输入头上，如果是，返回该输入头的索引，若没有则返回-1
     *
     * @param point {@link Point}
     * @return int
     */
    public int checkInputFocused(Point point) {
        if (this.inputRectangleList.isEmpty()) {
            return -1;
        }
        int fields = width / this.inputRectangleList.size();
        for (int index = 0; index < inputRectangleList.size(); index++) {
            Rectangle rectangle = this.inputRectangleList.get(index);
            rectangle.x = this.x + fields * index + fields / 2 - ioSize / 2;
            rectangle.y = y - ioLength - ioSize;
            if (rectangle.contains(point)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 检查Point是否在输入头上，如果是，返回该输入头的索引，若没有则返回-1
     *
     * @param point {@link Point}
     * @return int
     */
    public int checkOutputFocused(Point point) {
        if (this.outputRectangleList.isEmpty()) {
            return -1;
        }
        int fields = width / this.outputRectangleList.size();
        for (int index = 0; index < outputRectangleList.size(); index++) {
            Rectangle rectangle = this.outputRectangleList.get(index);
            rectangle.x = this.x + fields * index + fields / 2 - ioSize / 2;
            rectangle.y = this.y + bodyHeight + ioLength;
            if (rectangle.contains(point)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 设置指定位置的输入头为得到焦点，如果index为-1，表示全都没有焦点
     *
     * @param index int
     */
    public void setInputFocused(int index) {
        inputFocusList.replaceAll(ignored -> false);
        if (index != -1) {
            inputFocusList.set(index, true);
        }
    }

    /**
     * 设置指定位置的输出头为得到焦点，如果index为-1，表示全都没有焦点
     *
     * @param index int
     */
    public void setOutputFocused(int index) {
        Collections.fill(outputFocusList, false);
        if (index != -1) {
            outputFocusList.set(index, true);
        }
    }

    /**
     * 返回指定输入头的值，如果已经设置了输入信息，则返回该信息，如果没有设置，则返回说明信息
     *
     * @param index int
     * @return {@link String}
     */
    public String getInputValueByIndex(int index) {
        Parameter parameter = workModule.getInputedParameterList().get(index);
        if (StringUtils.isEmpty(parameter.getValue())) {
            return Application.getString("module.input.key") +
                    parameter.getKey() +
                    Application.getString("module.input.input_format") +
                    (StringUtils.isEmpty(parameter.getSelectedValues()) ?
                            parameter.getDefaultValue() :
                            Arrays.toString(parameter.getSelectedValues())) +
                    Application.getString("module.output.description") +
                    parameter.getDescription();
        } else {
            return Application.getString("module.input.key") +
                    parameter.getKey() +
                    Application.getString("module.input.input") +
                    parameter.getValue() +
                    Application.getString("module.input.format") +
                    (StringUtils.isEmpty(parameter.getSelectedValues()) ?
                            parameter.getDefaultValue() :
                            Arrays.toString(parameter.getSelectedValues())) +
                    Application.getString("module.output.description") +
                    parameter.getDescription();
        }
    }

    /**
     * 返回指定输出头的信息，包括输出文件全路径，格式及说明
     *
     * @param index int
     * @return {@link String}
     */
    public String getOutputInfoByIndex(int index) {
        Parameter parameter = workModule.getOutputedParameterList().get(index);
        if (StringUtils.isEmpty(parameter.getValue())) {
            return Application.getString("module.output.output_format") +
                    parameter.getDefaultValue() +
                    Application.getString("module.output.description") +
                    parameter.getDescription();
        } else {
            return parameter.getValue() +
                    Application.getString("module.output.description") +
                    parameter.getDescription();
        }
    }

    /**
     * 返回指定输出头的输出文件格式
     *
     * @param index int
     * @return {@link String}
     */
    public String getOutputFormatByIndex(int index) {
        Parameter parameter = workModule.getOutputedParameterList().get(index);
        return parameter.getDefaultValue();
    }

    /**
     * 返回指定输出头的位置
     *
     * @param index int
     * @return {@link Point}
     */
    public Point getOutputPointByIndex(int index) {
        List<Parameter> outputParas = workModule.getOutputedParameterList();
        int fields = this.width / outputParas.size();
        int outputX = this.x + fields * index + fields / 2;
        int outputY = this.y + this.bodyHeight + this.ioLength + this.ioSize / 2;
        return new Point(outputX, outputY);
    }


    public WorkModule getWorkModule() {
        return workModule;
    }

    /**
     * 设置模块对象，并初始化其他相关信息
     *
     * @param workModule {@link WorkModule}
     */
    public void setWorkModule(WorkModule workModule) {
        this.workModule = workModule;
        //模块输入输出头信息
        ModuleInfo moduleInfo = workModule.getModuleInfo();
        for (int i = 0; i < moduleInfo.getInputList().size(); i++) {
            this.inputFocusList.add(false);
            this.inputRectangleList.add(new Rectangle(x, y, ioSize, ioSize));
        }
        for (int i = 0; i < moduleInfo.getOutputList().size(); i++) {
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
        builder.append("\r\n");
        //添加输入信息
        builder.append(Application.getString("module.tip.input"));
        for (Parameter parameter : workModule.getInputedParameterList()) {
            builder.append(parameter.getKey());
            builder.append("\r\n");
            if (StringUtils.isEmpty(parameter.getValue())) {
                builder.append(Application.getString("module.tip.format"));
                builder.append((StringUtils.isEmpty(parameter.getSelectedValues()) ?
                        parameter.getDefaultValue() :
                        Arrays.toString(parameter.getSelectedValues())));
            } else {
                builder.append(parameter.getValue());
            }
            builder.append("\r\n");
        }
        //添加输出信息
        builder.append(Application.getString("module.tip.output"));
        for (Parameter parameter : workModule.getOutputedParameterList()) {
            builder.append(StringUtils.isEmpty(parameter.getValue()) ?
                    parameter.getDefaultValue() : parameter.getValue());
            builder.append("\r\n");
        }
        //添加其他参数信息
        builder.append(Application.getString("module.tip.parameter"));
        for (Parameter parameter : workModule.getParameterList()) {
            if (parameter.isSelected()) {
                builder.append(parameter.getKey());
                if (!parameter.isFlag()) {
                    //如果是需要设置值的参数
                    builder.append("：");
                    builder.append(parameter.getValue());
                }
                builder.append("\r\n");
            }
        }
        return builder.toString();
    }
}
