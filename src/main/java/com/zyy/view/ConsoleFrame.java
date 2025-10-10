package com.zyy.view;

import com.zyy.utils.Application;

import javax.swing.JFrame;
import java.awt.BorderLayout;

/**
 * 控制台的输出信息展示窗口，单例模式
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/4 15:52
 */
public class ConsoleFrame extends JFrame {

    private static ConsoleFrame instance = new ConsoleFrame();

    private final ConsolePanel consolePanel;

    /**
     * 私有构造方法，不允许外部创建此类实例对象
     */
    private ConsoleFrame(){
        this.setTitle(Application.getString("consoleFrame.title"));
        this.setSize(500, 600);
        this.setLocation(0, 0);
        this.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        this.setVisible(false);

        consolePanel = new ConsolePanel();
        this.getContentPane().add(consolePanel, BorderLayout.CENTER);
    }

    @Override
    public void dispose() {
        consolePanel.disposePanel();
        super.dispose();
    }

    /**
     * 显示控制台输出信息窗口
     */
    public static void showConsole(){
        instance.setVisible(true);
    }

    /**
     * 销毁窗口，同时销毁该实例对象
     */
    public static void disposeConsole(){
        if (instance != null) {
            instance.dispose();
            instance = null;
        }
    }

    /**
     * 更新界面UI语言文本
     */
    public static void updateUILanguage(){
        if (instance == null) {
            return;
        }
        instance.setTitle(Application.getString("consoleFrame.title"));
        instance.consolePanel.updateUILanguage();
    }
}
