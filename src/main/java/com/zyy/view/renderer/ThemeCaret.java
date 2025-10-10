package com.zyy.view.renderer;

import javax.swing.text.DefaultCaret;
import javax.swing.text.JTextComponent;
import java.awt.*;

/**
 * 自定义的光标，可更改颜色等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public class ThemeCaret extends DefaultCaret {

    public ThemeCaret(JTextComponent component){
        component.setCaretColor(Theme.viewForeground);
        component.setCaret(this);
        this.setBlinkRate(500);
        this.setVisible(true);
        this.setSelectionVisible(true);
        component.setCursor(new Cursor(Cursor.TEXT_CURSOR));
    }
}
