package com.zyy.view.flow;

import com.zyy.flow.ModuleInfo;
import com.zyy.flow.WorkflowTemplate;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.Theme;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragGestureListener;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceContext;
import java.awt.dnd.DragSourceDragEvent;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.dnd.DragSourceEvent;
import java.awt.dnd.DragSourceListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Rectangle2D;

/**
 * 工作流模板的组件，代表各个模板的可视化图形，
 * 并且能够进行鼠标的拖拽，用来将该工作流模板拖放到工作流面板中，构成工作流程。
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 11:19
 */
public class WorkflowTemplateItemView extends JLabel implements DragGestureListener, DragSourceListener {
    private final WorkflowTemplate template;

    private Color color = Theme.viewForeground;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param template {@link ModuleInfo}
     */
    public WorkflowTemplateItemView(WorkflowTemplate template) {
        this.template = template;
        Dimension dimension = new Dimension(40, 40);
        this.setPreferredSize(dimension);
        this.setMinimumSize(dimension);
        this.setMaximumSize(dimension);

        if (template != null) {
            //设置拖放功能
            DragSource dragSource = DragSource.getDefaultDragSource();
            int action = DnDConstants.ACTION_COPY;
            dragSource.createDefaultDragGestureRecognizer(this, action, this);

            String tip = this.template.getName() + " - " +
                    this.template.getModuleTemplateList().size() +
                    "个模块\r\n      " + this.template.getDescription();
            this.setToolTipText(tip);
            addListener();
        }
    }

    @Override
    public void dragGestureRecognized(DragGestureEvent dge) {
        //当识别到拖放后，将模块名称包装为可转移的类对象，然后发送出去
        Transferable transferable = new StringSelection("T:" + template.getName());
        dge.startDrag(DragSource.DefaultCopyNoDrop, transferable, this);
    }

    @Override
    public void dragEnter(DragSourceDragEvent dsde) {
        //当进入拖动状态时，调用次方法，设置光标
        DragSourceContext dsc = dsde.getDragSourceContext();
        int action = dsde.getDropAction();
        if ((action & DnDConstants.ACTION_COPY) != 0) {
            dsc.setCursor(DragSource.DefaultCopyDrop);
        } else {
            dsc.setCursor(DragSource.DefaultCopyNoDrop);
        }
    }

    @Override
    public void dragOver(DragSourceDragEvent dsde) {

    }

    @Override
    public void dropActionChanged(DragSourceDragEvent dsde) {

    }

    @Override
    public void dragExit(DragSourceEvent dse) {
        dse.getDragSourceContext().setCursor(DragSource.DefaultCopyNoDrop);
    }

    @Override
    public void dragDropEnd(DragSourceDropEvent dsde) {

    }

    //添加相关事件监听器
    private void addListener() {
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                color = Theme.viewForeground;
                repaint();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                color = Theme.viewSelectedBackground;
                repaint();
            }
        });
    }

    @Override
    public void paint(Graphics g) {
        Color c = g.getColor();

        g.setColor(color);
        //=======绘制边框==============
        g.drawLine(0, 0, 0, getHeight() - 1 - 4);
        g.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight() - 1 - 4);
        //需要绘制两个输入的半圆和一个输出的半圆，所以上下两条边框需要分段绘制
        // 输入端的三条线段（中间包含了两个表示输入的半圆）
        g.drawLine(0, 0, getWidth() / 3 - 4, 0);
        g.drawLine(getWidth() / 3 + 4, 0, getWidth() / 3 * 2 - 4, 0);
        g.drawLine(getWidth() / 3 * 2 + 4, 0, getWidth() - 1, 0);
//        //中间的两条线段（中间包含了一个表示输入的半圆）
//        g.drawLine(0, getHeight() / 2 - 1, getWidth() / 2 - 4, getHeight() / 2 - 1);
//        g.drawLine(getWidth() / 2 + 4, getHeight() / 2 - 1, getWidth() - 1, getHeight() / 2 - 1);
        //输出端的两条线段（中间包含了一个表示输出的半圆）
        g.drawLine(0, getHeight() - 1 - 4, getWidth() / 2 - 4, getHeight() - 1 - 4);
        g.drawLine(getWidth() / 2 + 4, getHeight() - 1 - 4, getWidth() - 1, getHeight() - 1 - 4);

        //绘制输入端的两个半圆
        g.drawArc(getWidth() / 3 - 4, -4, 8, 8, 0, -180);
        g.drawArc(getWidth() / 3 * 2 - 4, -4, 8, 8, 0, -180);
//        //绘制中间的一个半圆
//        g.drawArc(getWidth() / 2 - 4, getHeight() / 2 - 1 - 8, 8, 8, 0, -180);
        //绘制输出端的一个半圆
        g.drawArc(getWidth() / 2 - 4, getHeight() - 1 - 8, 8, 8, 0, -180);

        //绘制模块的名字
        drawModuleName(g);

        g.setColor(c);
    }

    //绘制模块的名字，如果一行写不下就换成两行
    private void drawModuleName(Graphics g) {
        if (template == null || StringUtils.isEmpty(template.getName())) {
            return;
        }
        char[] name = template.getName().toCharArray();
        FontMetrics metrics = g.getFontMetrics();
        Rectangle2D rect = metrics.getStringBounds(name, 0, name.length, g);
        int rectWidth = (int) rect.getWidth();
        int rectHeight = (int) rect.getHeight();
        if (rect.getWidth() > getWidth() - 6) {
            //如果太宽，则逐个绘制字符，超出宽度则换行
            int x = 3, y = rectHeight;
            for (char c : name) {
                int width = metrics.charWidth(c);
                if (x + width > getWidth() - 3) {
                    //太宽了，换下一行
                    y += rectHeight;
                    x = 3;
                }
                if (y / rectHeight > 2) {
                    //不再绘制
                    break;
                }
                g.drawString(String.valueOf(c), x, y);
                x += width;
            }
        } else {
            g.drawString(template.getName(), (getWidth() - rectWidth) / 2, getHeight() / 2);
        }
    }
}
