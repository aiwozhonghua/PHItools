package com.zyy.view.renderer;

import java.awt.Color;

/**
 * 定义了关于生物信息学相关的元素的颜色，以统一用色
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public enum BioColor {
    A(new Color(60, 196, 60)),
    T(new Color(242, 95, 95)),
    G(new Color(181, 81, 245)),
    C(new Color(84, 213, 253)),
    U(new Color(24, 70, 220)),
    Trp(new Color(224, 238, 247)),
    Ala(new Color(195, 227, 232)),
    Gly(new Color(169, 219, 215)),
    Ser(new Color(224, 167, 121)),
    Pro(new Color(236, 207, 225)),
    Val(new Color(221, 232, 165)),
    Thr(new Color(149, 178, 60)),
    Leu(new Color(98, 141, 62)),
    Lys(new Color(242, 203, 221)),
    Glu(new Color(102, 79, 71)),
    His(new Color(213, 233, 231)),
    Arg(new Color(153, 185, 136)),
    Tyr(new Color(63, 110, 92)),
    Cys(new Color(191, 83, 92)),
    Asp(new Color(229, 55, 68)),
    Phe(new Color(237, 136, 75)),
    Asn(new Color(232, 195, 115)),
    Ile(new Color(236, 135, 133)),
    Gln(new Color(253, 240, 0)),
    Met(new Color(0, 173, 237)),
    OTHER(new Color(100, 103, 101));


    private final Color color;

    /**
     * 创建一个生物颜色枚举对象
     * @param color {@link Color}
     */
    private BioColor(Color color){
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
