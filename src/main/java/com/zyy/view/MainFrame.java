package com.zyy.view;


import com.zyy.base.SeqFormat;
import com.zyy.base.SeqIOTools;
import com.zyy.flow.ModuleCollection;
import com.zyy.flow.ModuleInfo;
import com.zyy.flow.WorkflowManager;
import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import com.zyy.view.genome.ContigInfoPanel;
import com.zyy.view.genome.GenomeInfoPanel;
import org.biojava.nbio.core.sequence.DNASequence;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 程序的主窗口，包括菜单来、工具栏、主要工作面板等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/27
 */
public class MainFrame extends JFrame {

    private MainMenuBar menuBar;
    private MainToolBar toolBar;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JTabbedPane tabbedPane;
    private WorkSpacePanel workSpacePanel;

    /**
     * 构造方法，创建此类实例对象
     */
    public MainFrame() {
        initWindow();
        initMenuBar();
        initToolBar();
        initStatusBar();

        initMainPanel();

        this.setVisible(true);
    }

    //初始化程序的主面板
    private void initMainPanel() {
        tabbedPane = new CloseableTabbedPane();

        workSpacePanel = new WorkSpacePanel();
        tabbedPane.addTab(
                Application.getString("mainFrame.tabbedPane.title"),
                null, workSpacePanel,
                Application.getString("mainFrame.tabbedPane.tip"));

        this.getContentPane().add(tabbedPane, BorderLayout.CENTER);
    }

    //初始化窗口属性
    private void initWindow() {
        Dimension dimension = new Dimension(800, 600);
        this.setMinimumSize(dimension);
        this.setSize(dimension);
        this.setLocationRelativeTo(null);
        this.setTitle(Application.getString("mainFrame.title"));
        this.getContentPane().setLayout(new BorderLayout());
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitSystem();
            }
        });
    }

    //更新UI界面
    public void updateUILanguage() {
        this.setTitle(Application.getString("mainFrame.title"));
        tabbedPane.setTitleAt(0, Application.getString("mainFrame.tabbedPane.title"));
        tabbedPane.setToolTipTextAt(0, Application.getString("mainFrame.tabbedPane.tip"));

        //将tabbedPane中的组件也进行更新
        Component[] components = tabbedPane.getComponents();
        if (components != null) {
            for (Component component : tabbedPane.getComponents()) {
                if (component instanceof GenomeInfoPanel genomeInfoPanel) {
                    genomeInfoPanel.updateUILanguage();
                }
            }
        }

        //将其他组件也都更新UI
        menuBar.updateUILanguage();
        toolBar.updateUILanguage();
        workSpacePanel.updateUILanguage();
        ConsoleFrame.updateUILanguage();
    }

    //初始化菜单栏
    private void initMenuBar() {
        menuBar = new MainMenuBar(this);
        this.setJMenuBar(menuBar);
    }

    //初始化工具栏
    private void initToolBar() {
        toolBar = new MainToolBar(this, "toolbar", JToolBar.HORIZONTAL);
        this.getContentPane().add(toolBar, BorderLayout.NORTH);
    }

    //添加底部的提示文本框
    private void initStatusBar() {
        statusLabel = new JLabel(Application.getString("mainFrame.prompt.ready"));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        progressBar = new JProgressBar(JProgressBar.HORIZONTAL);
        progressBar.setVisible(false);
        progressBar.setIndeterminate(true);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        statusPanel.add(progressBar, BorderLayout.EAST);
        this.getContentPane().add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * 退出系统，需要做一些检查和确认工作
     */
    public void exitSystem() {
        if (WorkflowManager.getInstance().isRunning()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("mainFrame.exit.error"));
            return;
        }
        int option = JOptionPane.showConfirmDialog(
                this,
                Application.getString("mainFrame.exit.message"),
                Application.getString("mainFrame.exit.title"),
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            toolBar.dispose();
            workSpacePanel.disposePanel();
            ConsoleFrame.disposeConsole();
            dispose();
            System.exit(0);
        }
    }

    /**
     * 运行工作流，成功返回true
     *
     * @return boolean
     */
    public boolean runWorkFlow() {
        //点击启动分析流程时，应该将界面跳回到工作流面板
        this.tabbedPane.setSelectedIndex(0);
        return workSpacePanel.runWorkFlow();
    }

    /**
     * 设置状态栏中的提示字符串
     *
     * @param prompt {@link String}
     */
    public void changePromptLabel(String prompt) {
        statusLabel.setText(prompt);
        statusLabel.setToolTipText(prompt);
    }

    /**
     * 设置状态栏中的进度条是否显示
     *
     * @param visible boolean
     */
    public void changeProgressBar(boolean visible) {
        progressBar.setVisible(visible);
    }

    /**
     * 同时设置状态栏的提示语和进度条是否显示
     *
     * @param prompt  {@link String}
     * @param visible boolean
     */
    public void changeStatus(String prompt, boolean visible) {
        changePromptLabel(prompt);
        changeProgressBar(visible);
    }

    /**
     * 重置工作流
     */
    public void resetWorkFlow() {
        this.workSpacePanel.resetWorkFlow();
    }

    /**
     * 打开一个基因组文件
     */
    public void openGenome() {
        changeStatus(Application.getString("mainFrame.genome.prompt"), true);
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("mainFrame.genome.dialog.title"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (file == null || !file.exists()) {
                JOptionPane.showMessageDialog(this,
                        Application.getString("mainFrame.genome.dialog.error"));
                return;
            }
            String type = StringUtils.getType(file.getPath());
            LinkedHashMap<String, DNASequence> genome;
            if (type.equals("GBK")) {
                genome = SeqIOTools.getDNASeqMapByFile(file, SeqFormat.GENBANK);
            } else if (type.equals("FASTA")) {
                //表示是可以打开的基因组文件
                genome = SeqIOTools.getDNASeqMapByFile(file, SeqFormat.FASTA);
            } else {
                JOptionPane.showMessageDialog(this,
                        Application.getString("mainFrame.genome.dialog.error"));
                return;
            }
            if (genome != null && !genome.isEmpty()) {
                GenomeInfoPanel genomeInfoPanel = new GenomeInfoPanel();
                tabbedPane.addTab(FileUtils.getFileName(file.getPath()), null, genomeInfoPanel, file.getPath());
                tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);
                genomeInfoPanel.setGenome(genome);
            } else {
                JOptionPane.showMessageDialog(this,
                        Application.getString("mainFrame.genome.dialog.error1"),
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }
        }
        changeStatus(Application.getString("mainFrame.prompt.ready"), false);
    }

    /**
     * 从文件选择器中选择一个模块文件并加载到指定目录下，然后提示是否立即重启进行更新
     */
    public void loadModule() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("mainFrame.module.dialog.title"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(true);
        int option = fileChooser.showOpenDialog(this);
        File[] files;
        if (option == JFileChooser.APPROVE_OPTION) {
            files = fileChooser.getSelectedFiles();
            if (files == null || files.length <= 0) {
                return;
            }
        } else {
            return;
        }
        //首先检查这些文件是否都是有效的模块信息文件
        List<String> filePaths = new ArrayList<>();
        for (File file : files) {
            if (FileUtils.existInTargetDir(file, new File(Application.userModulesPath))) {
                JOptionPane.showMessageDialog(this,
                        file.getPath() + Application.getString("mainFrame.module.dialog.error1"));
                return;
            }
            ModuleInfo moduleInfo = ModuleCollection.getModuleInfoByXmlFile(file);
            if (moduleInfo == null) {
                JOptionPane.showMessageDialog(this,
                        file.getPath() + Application.getString("mainFrame.module.dialog.error2"));
                return;
            }

            filePaths.add(file.getPath());
        }

        //将文件复制到用户的模块目录下
        boolean result = FileUtils.copyFilesToTargetDir(filePaths, new File(Application.userModulesPath));
        if (!result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("mainFrame.module.dialog.error3"));
        } else {
            option = JOptionPane.showConfirmDialog(this,
                    Application.getString("mainFrame.module.dialog.success"));
            if (option == JOptionPane.YES_OPTION) {
                //立即重启
                restartApplication();
            }
        }
    }

    /**
     * 保存工作流
     */
    public void saveWorkflow() {
        workSpacePanel.saveWorkflow();
    }

    //重启应用程序
    private void restartApplication() {
        if (WorkflowManager.getInstance().isRunning()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("mainFrame.module.restart.error1"));
            return;
        }
        //如果符合退出条件，则调用运行时命令来重启应用
        //动态获取当前运行的java程序的名称，避免名称硬编码到代码中
        String applicationName = System.getProperty("sun.java.command");
        try {
            Runtime.getRuntime().exec(new String[]{"java", "-jar", applicationName});
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("mainFrame.module.restart.error2"));
            return;
        }
        //退出程序
        System.exit(0);
    }
}
