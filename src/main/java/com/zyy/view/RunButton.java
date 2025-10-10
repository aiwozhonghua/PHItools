package com.zyy.view;

import com.zyy.utils.Application;
import com.zyy.view.renderer.Theme;

import javax.swing.JButton;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;


/**
 * 运行和停止工作流的按钮
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/1 21:58
 */
public class RunButton extends JButton {

    private boolean run = false;

    private final int arc;

    /**
     * 构造方法，创建此类实例对象
     */
    public RunButton() {
        super();
        Object arcValue = UIManager.get("Button.arc");
        if (arcValue instanceof Integer sysArc) {
            this.arc = sysArc;
        } else {
            this.arc = 0;
        }
        this.setPreferredSize(new Dimension(30, 30));
        this.setBorderPainted(true);
        this.setRun(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Color c = g.getColor();

        //绘制图标
        g.setColor(Theme.viewForeground);
        if (run) {
            g.setColor(Theme.abortColor);
            g.fillRoundRect(getWidth() / 4, getHeight() / 4, getWidth() / 2, getHeight() / 2,
                    arc / 2, arc / 2);
        } else {
            g.drawLine(getWidth() / 4, getHeight() / 4, getWidth() / 4 * 3, getHeight() / 2);
            g.drawLine(getWidth() / 4, getHeight() / 4, getWidth() / 4, getHeight() / 4 * 3);
            g.drawLine(getWidth() / 4, getHeight() / 4 * 3, getWidth() / 4 * 3, getHeight() / 2);
        }

        g.setColor(c);
    }

    /**
     * 返回按钮的当前状态是否为运行状态
     *
     * @return boolean
     */
    public boolean isRun() {
        return run;
    }

    /**
     * 设置按钮是否属于运行时该显示的状态
     *
     * @param run boolean
     */
    public void setRun(boolean run) {
        this.run = run;
        if (run) {
            this.setToolTipText(Application.getString("runButton.stop"));
        } else {
            this.setToolTipText(Application.getString("runButton.run"));
        }
        repaint();
    }
}
