package com.zyy.view;

import javax.swing.JMenuItem;
import java.awt.event.ActionListener;

/**
 * 菜单项的封装类，添加了文本和动作事件监听器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/4
 */
public class ActionMenuItem extends JMenuItem {

    public ActionMenuItem(String text, String command, ActionListener listener) {
        super(text);
        this.setActionCommand(command);
        this.addActionListener(listener);
    }

}
