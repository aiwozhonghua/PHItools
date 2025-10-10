package com.zyy.view.designer;

import com.zyy.utils.Application;
import com.zyy.view.ActionMenuItem;
import com.zyy.view.renderer.ZyyBioTheme;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 模块设计器窗口
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 14:43
 */
public class ModuleDesignerFrame extends JFrame implements ActionListener {

    private final ModuleDesignerPanel designerPanel;

    private boolean busy = false;

    /**
     * 构造方法，创建此类实例对象
     */
    public ModuleDesignerFrame(){
        this.setSize(new Dimension(800, 800));
        this.setTitle(Application.getString("moduleDesignerFrame.title"));
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeFrame();
            }
        });

        designerPanel = new ModuleDesignerPanel();
        this.getContentPane().setLayout(new BorderLayout());
        this.getContentPane().add(designerPanel, BorderLayout.CENTER);

        addMenu();

        this.setVisible(true);
    }

    //添加菜单项
    private void addMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu(Application.getString("moduleDesignerFrame.file"));
        JMenuItem saveItem = new ActionMenuItem(
                Application.getString("moduleDesignerFrame.save"),
                "保存",this);
        JMenuItem resetItem = new ActionMenuItem(
                Application.getString("moduleDesignerFrame.reset"),
                "重置",this);
        JMenuItem loadItem = new ActionMenuItem(
                Application.getString("moduleDesignerFrame.loading"),
                "加载模块",this);
        JMenuItem exitItem = new ActionMenuItem(
                Application.getString("moduleDesignerFrame.exit"),
                "退出",this);
        fileMenu.add(saveItem);
        fileMenu.add(resetItem);
        fileMenu.addSeparator();
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        this.setJMenuBar(menuBar);
    }

    //关闭窗口
    private void closeFrame() {
        if (busy) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("moduleDesignerFrame.prompt1"));
            return;
        }
        int option = JOptionPane.showConfirmDialog(
                this,
                Application.getString("moduleDesignerFrame.prompt2"),
                Application.getString("moduleDesignerFrame.exit"),
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "保存" -> saveModule();
            case "重置" -> designerPanel.clearParameterInfo();
            case "加载模块" -> designerPanel.loadModuleInfo();
            case "退出" -> closeFrame();
        }
    }

    //保存模块
    private void saveModule() {
        busy = true;
        designerPanel.createModuleConfigFile();
        busy = false;
    }

    public static void main(String[] args) {
        ZyyBioTheme.setup();
        ZyyBioTheme.installLafInfo();

        Application.initSystemComponent();
        Application.initSystemConfig();
        new ModuleDesignerFrame();
    }
}
