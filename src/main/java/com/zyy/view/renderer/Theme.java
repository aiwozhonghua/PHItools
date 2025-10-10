package com.zyy.view.renderer;

import javax.swing.UIManager;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用于统一风格颜色等外观的类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public class Theme {
    //核酸颜色类型
    public static Map<Character, Color> nucleotideColorMap = new HashMap<>();
    //氨基酸颜色类型
    public static Map<Character, Color> aminoColorMap = new HashMap<>();

    //未知颜色，及全都不符合时显示的颜色
    public static final Color unknownColor = new Color(100, 103, 101);

    public static final Color errorColor = Color.red;
    public static final Color warnningColor = Color.orange;
    public static final Color viewBackground = UIManager.getColor("Panel.background");
    public static final Color viewForeground = UIManager.getColor("Panel.foreground");
    public static final Color workFlowPanelGridColor = new Color(217, 217, 217);
    public static final Color textColor = Color.black;
    public static final Color viewSelectedBackground = UIManager.getColor("TabbedPane.focusColor");
    public static final Color viewSelectedForeground = viewForeground;
    public static final Color minorBackground = new Color(113, 113, 113);
    public static final Color abortColor = new Color(194, 38, 38);

    static {
        nucleotideColorMap.put('A', new Color(60, 196, 60));
        nucleotideColorMap.put('T', new Color(242, 95, 95));
        nucleotideColorMap.put('G', new Color(181, 81, 245));
        nucleotideColorMap.put('C', new Color(84, 213, 253));
        nucleotideColorMap.put('U', new Color(24, 70, 220));

        aminoColorMap.put('W', new Color(224, 238, 247));
        aminoColorMap.put('A', new Color(195, 227, 232));
        aminoColorMap.put('G', new Color(169, 219, 215));
        aminoColorMap.put('S', new Color(224, 167, 121));
        aminoColorMap.put('P', new Color(236, 207, 225));
        aminoColorMap.put('V', new Color(221, 232, 165));
        aminoColorMap.put('T', new Color(149, 178, 60));
        aminoColorMap.put('L', new Color(98, 141, 62));
        aminoColorMap.put('K', new Color(242, 203, 221));
        aminoColorMap.put('E', new Color(102, 79, 71));
        aminoColorMap.put('H', new Color(213, 233, 231));
        aminoColorMap.put('R', new Color(153, 185, 136));
        aminoColorMap.put('Y', new Color(63, 110, 92));
        aminoColorMap.put('C', new Color(191, 83, 92));
        aminoColorMap.put('D', new Color(229, 55, 68));
        aminoColorMap.put('F', new Color(237, 136, 75));
        aminoColorMap.put('N', new Color(232, 195, 115));
        aminoColorMap.put('I', new Color(236, 135, 133));
        aminoColorMap.put('Q', new Color(253, 240, 0));
        aminoColorMap.put('M', new Color(0, 173, 237));
    }
}
