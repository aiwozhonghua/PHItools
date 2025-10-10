package com.zyy.view.module;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Stroke;

/**
 * 在工作流面板中展示的视图组建的父类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/11
 */
public abstract class ModuleComponent {
    protected static Color shadowColor = Color.gray;
    protected static Color runningColor = Color.green;
    protected static Color completedColor = Color.cyan;
    protected static Color disableColor = Color.lightGray;
    protected Stroke stroke = new BasicStroke(1);

    protected boolean selected = false;
    protected boolean focused = false;
    protected boolean enable = true;
    protected boolean running = false;
    protected boolean completed = false;
    protected boolean error = false;

    protected int x, y;
    protected int width, height;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param x int
     * @param y int
     */
    public ModuleComponent(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * 绘制组件视图
     *
     * @param g {@link Graphics}
     */
    public abstract void paintComponent(Graphics g);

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

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (this.running) {
            //运行、完成、错误是互斥的
            this.completed = false;
            this.error = false;
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        if (this.completed) {
            //运行、完成、错误是互斥的
            this.running = false;
            this.error = false;
        }
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
        if (this.error) {
            this.running = false;
            this.completed = false;
        }
    }

    /**
     * 获取当前组件的矩形信息
     *
     * @return Rectangle
     */
    public Rectangle getRectangle() {
        return new Rectangle(x, y, width, height);
    }

    /**
     * 将所有状态均重置
     */
    public void reset() {
        selected = false;
        focused = false;
        enable = false;
        running = false;
        completed = false;
        error = false;
    }

    /**
     * 将关于运行时的状态恢复
     */
    public void resetRunStatus(){
        running = false;
        completed = false;
        error = false;
    }

    /**
     * 模块状态枚举类
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/12/5 8:46
     */
    public enum ModuleStatus{
        running, completed, error;
    }
}
