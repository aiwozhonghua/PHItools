package com.zyy.view.module;

import com.zyy.utils.Application;
import com.zyy.view.renderer.Theme;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;

/**
 * 模块之间的连接线
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/11
 */
public class ArrowComponent extends ModuleComponent {

    private final WorkModuleComponent startComponent;
    private WorkModuleComponent endComponent;
    private final int startIndex;
    private int endIndex;
    private String label;
    private int targetX, targetY;
    private Rectangle labelRectangle;
    private boolean available = true;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param startComponent {@link WorkModuleComponent}
     * @param startIndex     int
     * @param endComponent   {@link WorkModuleComponent}
     * @param endIndex       int
     * @param label          {@link String}
     */
    public ArrowComponent(WorkModuleComponent startComponent, int startIndex,
                          WorkModuleComponent endComponent, int endIndex, String label) {
        super(0, 0);
        this.startComponent = startComponent;
        this.startIndex = startIndex;
        this.endComponent = endComponent;
        this.endIndex = endIndex;
        if (startComponent == null || endComponent == null || startComponent == endComponent) {
            //如果为空，或者自己的输出连到自己的输入上，表示当前线条不应该显示，则关闭
            available = false;
            return;
        }
        this.label = label;
        if (this.label == null) {
            this.label = "未知";
        }
        update();
    }

    /**
     * 该构造方法在新建此类实例对象时调用，因为不知道终端位置
     *
     * @param startComponent {@link WorkModuleComponent}
     * @param startIndex     int
     * @param label          {@link String}
     */
    public ArrowComponent(WorkModuleComponent startComponent, int startIndex, String label) {
        super(0, 0);
        this.startComponent = startComponent;
        this.startIndex = startIndex;

        Point startPoint = startComponent.getOutputPointByIndex(startIndex);
        this.x = startPoint.x;
        this.y = startPoint.y;
        this.targetX = this.x;
        this.targetY = this.y;
        this.label = label;
        if (this.label == null) {
            this.label = Application.getString("module.arrow.label");
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        if (!available) {
            return;
        }
        //绘制线段及箭头
        Graphics2D g2 = (Graphics2D) g;
        Color srcColor = g2.getColor();

        g2.setColor(Theme.viewForeground);
        g2.setStroke(stroke);

        if (!enable) {
            g2.setColor(disableColor);
        } else if (running) {
            g2.setColor(runningColor);
        } else if (completed) {
            g2.setColor(completedColor);
        } else if (error) {
            g2.setColor(Theme.errorColor);
        } else if (selected || focused) {
            g2.setColor(Theme.viewSelectedBackground);
        }

        //绘制线段
        g2.drawLine(x, y, targetX, targetY);
        //绘制箭头
        // 计算箭头方向
        double angle = Math.atan2(targetY - y, targetX - x);
        // 箭头大小
        int size = 10;
        g2.fill(new Polygon(
                new int[]{(int) (targetX - size * Math.cos(angle - Math.PI / 6)),
                        targetX,
                        (int) (targetX - size * Math.cos(angle + Math.PI / 6))},
                new int[]{(int) (targetY - size * Math.sin(angle - Math.PI / 6)),
                        targetY,
                        (int) (targetY - size * Math.sin(angle + Math.PI / 6))},
                3));
        //绘制标签，表示这个输入输出是什么格式的文件
        FontMetrics metrics = g2.getFontMetrics();
        if (labelRectangle == null) {
            labelRectangle = metrics.getStringBounds(label, g2).getBounds();
        }
        labelRectangle.x = (int) (Math.min(x, targetX) + (Math.abs(targetX - x) - labelRectangle.getWidth()) / 2);
        labelRectangle.y = (int) (Math.min(y, targetY) + (Math.abs(targetY - y) - labelRectangle.getHeight()) / 2);
        g2.drawString(label, labelRectangle.x, labelRectangle.y + labelRectangle.height);

        g2.setColor(srcColor);
    }

    /**
     * 更新参数信息
     */
    public void update() {
        if (!available) {
            return;
        }
        Point startPoint = startComponent.getOutputPointByIndex(startIndex);
        Point endPoint = endComponent.getInputPointByIndex(endIndex);
        this.x = startPoint.x;
        this.y = startPoint.y;
        this.targetX = endPoint.x;
        this.targetY = endPoint.y;
    }

    /**
     * 检查该箭头是否被鼠标选中
     * @param point {@link Point}
     * @return boolean
     */
    public boolean checkSelected(Point point) {
        if (labelRectangle == null) {
            return false;
        } else {
            return labelRectangle.contains(point);
        }
    }

    public WorkModuleComponent getStartComponent() {
        return startComponent;
    }


    public WorkModuleComponent getEndComponent() {
        return endComponent;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }

    public void setTargetX(int targetX) {
        this.targetX = targetX;
    }

    public void setTargetY(int targetY) {
        this.targetY = targetY;
    }

    public String getLabel() {
        return label;
    }

    public boolean isAvailable() {
        return available;
    }
}
