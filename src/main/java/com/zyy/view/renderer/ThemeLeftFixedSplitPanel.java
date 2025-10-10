package com.zyy.view.renderer;

import javax.swing.JSplitPane;
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * 分割面板，该面板能够根据缩放自动调整分割比例，并且设置了分隔条的相关参数，便于全局统一
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/7
 */
public class ThemeLeftFixedSplitPanel extends JSplitPane {

    private double proportion = 0;
    private int i = 1;

    /**
     * 默认分割比例为0.5
     */
    public ThemeLeftFixedSplitPanel() {
        setDividerLocation(0.5f);
        setContinuousLayout(true);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (i <= 2) {
                    setDividerLocation(proportion);
                    i++;
                }
            }
        });
    }

    @Override
    public void setDividerLocation(double proportionalLocation) {
        super.setDividerLocation(proportionalLocation);
        this.proportion = proportionalLocation;
    }
}
