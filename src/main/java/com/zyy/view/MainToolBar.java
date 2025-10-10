package com.zyy.view;

import com.zyy.flow.WorkflowManager;
import com.zyy.utils.Application;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

/**
 * 主程序的工具栏
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/3 15:53
 */
public class MainToolBar extends JToolBar implements ActionListener{

    private final MainFrame mainFrame;

    private final JButton homeButton;
    private final RunButton runButton;
    private final JButton selectHomeButton;
    private final JComboBox<String> workPanelComboBox;
    private final JButton resetButton;
    private final JButton saveFlowButton;

    private Timer timer;

    /**
     * 构造方法，创建此类实例对象
     * @param name String
     * @param orientation int
     */
    public MainToolBar(MainFrame mainFrame, String name, int orientation) {
        super(name, orientation);
        this.mainFrame = mainFrame;

        setLayout(new FlowLayout(FlowLayout.CENTER, 3, 3));

        //工作目录相关的工具按钮，包括打开目录，更换目录
        homeButton = new JButton(UIManager.getIcon("FileChooser.homeFolderIcon"));
        homeButton.setToolTipText(Application.workDirPath);
        homeButton.setActionCommand("homeButton");
        homeButton.addActionListener(this);
        selectHomeButton = new JButton(UIManager.getIcon("FileView.computerIcon"));
        selectHomeButton.setActionCommand("selectHomeButton");
        selectHomeButton.setToolTipText(Application.getString("mainToolbar.selectHome.tip"));
        selectHomeButton.addActionListener(this);
        this.add(homeButton);
        this.add(selectHomeButton);
        this.addSeparator(new Dimension(10, 30));

        workPanelComboBox = new JComboBox<>(
                new String[]{Application.getString("mainToolbar.workPanel.comboBox")});
        this.add(workPanelComboBox);

        runButton = new RunButton();
        runButton.setActionCommand("runButton");
        this.add(runButton);
        runButton.addActionListener(this);

        this.addSeparator(new Dimension(10, 30));

        resetButton = new JButton(UIManager.getIcon("PasswordField.revealIcon"));
        resetButton.setToolTipText(Application.getString("mainToolbar.resetButton.tip"));
        resetButton.setActionCommand("resetFlow");
        resetButton.addActionListener(this);
        this.add(resetButton);

        saveFlowButton = new JButton(UIManager.getIcon("FileView.floppyDriveIcon"));
        saveFlowButton.setToolTipText(Application.getString("mainToolbar.saveFlowButton.tip"));
        saveFlowButton.setActionCommand("saveFlow");
        saveFlowButton.addActionListener(this);
        this.add(saveFlowButton);
    }

    /**
     * 更新UI界面的语言文本
     */
    public void updateUILanguage(){
        selectHomeButton.setToolTipText(Application.getString("mainToolbar.selectHome.tip"));
        workPanelComboBox.removeAllItems();
        workPanelComboBox.addItem(Application.getString("mainToolbar.workPanel.comboBox"));
        resetButton.setToolTipText(Application.getString("mainToolbar.resetButton.tip"));
        saveFlowButton.setToolTipText(Application.getString("mainToolbar.saveFlowButton.tip"));
        runButton.setRun(runButton.isRun());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "runButton" -> runWorkFlow();
            case "homeButton" -> openHomeDir();
            case "selectHomeButton" -> selectHomeDir();
            case "resetFlow" -> mainFrame.resetWorkFlow();
            case "saveFlow" -> mainFrame.saveWorkflow();
        }
    }

    //选择工作目录
    private void selectHomeDir() {
        if (WorkflowManager.getInstance().isRunning()) {
            JOptionPane.showMessageDialog(mainFrame,
                    Application.getString("mainToolbar.selectHome.warning"));
            return;
        }
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("mainToolbar.selectHome.title"));
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setSelectedFile(new File(Application.workDirPath));
        int option = fileChooser.showOpenDialog(mainFrame);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (file.isDirectory()) {
                boolean result = Application.setWorkSpace(file.getPath());
                if (!result) {
                    JOptionPane.showMessageDialog(mainFrame,
                            Application.getString("mainToolbar.selectHome.error1") +
                                    file.getPath() +
                                    Application.getString("mainToolbar.selectHome.error2"));
                } else {
                    homeButton.setToolTipText(file.getPath());
                }
            }
        }
    }

    //打开工作目录
    private void openHomeDir() {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            //如果当前操作系统支持打开文件管理器
            String filePath = Application.workDirPath;
            try {
                Desktop.getDesktop().open(new File(filePath));
            } catch (IOException e) {
                JOptionPane.showMessageDialog(mainFrame,
                        Application.getString("mainToolbar.openHome.error1") +
                                Application.workDirPath +
                                Application.getString("mainToolbar.openHome.error2"));
            }
        } else {
            JOptionPane.showMessageDialog(mainFrame,
                    Application.getString("mainToolbar.openHome.error"));
        }
    }

    //运行工作流
    private void runWorkFlow() {
        WorkflowManager manager = WorkflowManager.getInstance();
        if (manager.isRunning()) {
            //如果是运行状态，表示要停止
            manager.stop();
            runButton.setRun(false);
            mainFrame.changeStatus(Application.getString("mainFrame.prompt.ready"), false);
        } else {
            boolean result = mainFrame.runWorkFlow();
            if (result) {
                //如果正常运行成功
                runButton.setRun(true);
                mainFrame.changeStatus(Application.getString("workflow.running"), true);
                //循环检测运行是否结束
                timer = new Timer(200, e -> {
                    if (!manager.isRunning()) {
                        timer.stop();
                        SwingUtilities.invokeLater(() -> {
                            runButton.setRun(false);
                            mainFrame.changeStatus(Application.getString("mainFrame.prompt.ready"), false);
                        });
                    }
                });
                timer.setRepeats(true);
                timer.start();
            }
        }
    }

    /**
     * 当程序运行停止时，销毁相关资源
     */
    public void dispose(){
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }
}
