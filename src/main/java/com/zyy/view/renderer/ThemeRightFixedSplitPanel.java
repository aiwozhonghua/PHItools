package com.zyy.view.renderer;

import javax.swing.JSplitPane;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * 分割面板，该面板能够根据缩放自动调整分割比例，并且设置了分隔条的相关参数，便于全局统一
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/7
 */
public class ThemeRightFixedSplitPanel extends JSplitPane {

    private double proportion = 0;
    private int i = 1;
    private int preSize = 0;
    private int preLocation = 0;

    /**
     * 默认分割比例为0.5
     */
    public ThemeRightFixedSplitPanel() {
        setDividerLocation(0.5f);
        setContinuousLayout(true);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (i <= 3) {
                    setDividerLocation(proportion);
                    i++;
                } else {
                    //若要右边在缩放窗口时固定不动，需要根据比例来计算
                    int location = preLocation;
                    int curSize = getOrientation() == HORIZONTAL_SPLIT ? getWidth() : getHeight();
                    setDividerLocation(location + curSize - preSize);
                }
                preSize = getOrientation() == HORIZONTAL_SPLIT ? getWidth() : getHeight();
                preLocation = getDividerLocation();
            }
        });
        addPropertyChangeListener("dividerLocation", new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                //如果在窗口大小没改变的情况下，改变分割线位置，则记录下来，否则不记录
                int curSize = getOrientation() == HORIZONTAL_SPLIT ? getWidth() : getHeight();
                if (preSize == curSize) {
                    preLocation = getDividerLocation();
                }
            }
        });
    }

    @Override
    public void setDividerLocation(double proportionalLocation) {
        super.setDividerLocation(proportionalLocation);
        this.proportion = proportionalLocation;
    }

    public void setI(int i) {
        this.i = i;
    }

}
