package com.zyy.view.designer;

import com.zyy.flow.ModuleCollection;
import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.jdom2.Document;
import org.jdom2.Element;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;

/**
 * 模块设计器额内容面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 14:49
 */
public class ModuleDesignerPanel extends JPanel {

    private final BaseInfoPanel infoPanel;
    private final ParameterPanel inputPanel;
    private final ParameterPanel outputPanel;
    private final OutputAndPrefixParameterPanel prefixPanel;
    private final ParameterPanel runParameterPanel;

    private final JProgressBar progressBar;

    /**
     * 构造方法，创建此类实例对象
     */
    public ModuleDesignerPanel() {
        infoPanel = new BaseInfoPanel();
        inputPanel = new InputParameterPanel();
        outputPanel = new OutputParameterPanel();
        prefixPanel = new OutputAndPrefixParameterPanel();
        runParameterPanel = new RunParameterPanel();

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);
        progressBar.setMaximum(100);
        progressBar.setMinimum(0);
        initUI();
    }

    //初始化UI界面
    private void initUI() {
        this.setLayout(new GridBagLayout());

        JScrollPane infoScrollPane = new JScrollPane(infoPanel);
        infoScrollPane.getVerticalScrollBar().setUnitIncrement(15);
        infoScrollPane.getHorizontalScrollBar().setUnitIncrement(15);

        infoScrollPane.setBorder(BorderFactory.createTitledBorder(
                Application.getString("moduleDesignerPanel.baseTitle")));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("moduleDesignerPanel.inputTitle")));
        outputPanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("moduleDesignerPanel.outputTitle")));
        prefixPanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("moduleDesignerPanel.prefixTitle")));
        runParameterPanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("moduleDesignerPanel.runTitle")));

        GridBagConstraints bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 0;
        bagConstraints.gridy = 0;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.weightx = 0.5;
        bagConstraints.weighty = 0.2;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(infoScrollPane, bagConstraints);

        bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 0;
        bagConstraints.gridy = 1;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.weightx = 0.5;
        bagConstraints.weighty = 0.4;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(inputPanel, bagConstraints);

        bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 0;
        bagConstraints.gridy = 2;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.weightx = 0.5;
        bagConstraints.weighty = 0.4;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(outputPanel, bagConstraints);

        bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 1;
        bagConstraints.gridy = 0;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.weightx = 0.5;
        bagConstraints.weighty = 0.2;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(prefixPanel, bagConstraints);

        bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 1;
        bagConstraints.gridy = 1;
        bagConstraints.gridheight = 2;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.weightx = 0.5;
        bagConstraints.weighty = 0.8;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(runParameterPanel, bagConstraints);

        bagConstraints = new GridBagConstraints();
        bagConstraints.gridx = 0;
        bagConstraints.gridy = 3;
        bagConstraints.gridwidth = 2;
        bagConstraints.weightx = 1;
        bagConstraints.fill = GridBagConstraints.BOTH;
        bagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(progressBar, bagConstraints);

        progressBar.setVisible(false);
    }

    /**
     * 清空所有参数信息
     */
    public void clearParameterInfo(){
        infoPanel.clearInfos();
        inputPanel.clearInfos();
        outputPanel.clearInfos();
        prefixPanel.clearInfos();
        runParameterPanel.clearInfos();
    }

    /**
     * 生成模块配置文件
     */
    public void createModuleConfigFile() {
        progressBar.setVisible(true);
        //1.检查输入是否符合要求
        if (infoPanel.invalidParameters() ||
                inputPanel.invalidParameters() ||
                outputPanel.invalidParameters() ||
                prefixPanel.invalidParameters() ||
                runParameterPanel.invalidParameters()) {
            progressBar.setVisible(false);
            return;
        }
        progressBar.setValue(20);

        //2.选择要导出的路径
        File dir = selectSavingDir();
        if (dir == null) {
            progressBar.setVisible(false);
            return;
        }
        File targetFile = new File(dir, infoPanel.getModuleName() + ".xml");
        try {
            targetFile.createNewFile();
        } catch (IOException e) {
            progressBar.setVisible(false);
            return;
        }
        progressBar.setValue(30);

        //3.生成xml文件对象
        Document document = new Document();
        Element rootElement = new Element("moduleInfo");
        document.setRootElement(rootElement);
        Element moduleElement = new Element(infoPanel.getModuleName());
        rootElement.addContent(moduleElement);
        progressBar.setValue(40);
        //解析模块基础信息
        infoPanel.createModuleInfoElement(moduleElement);
        progressBar.setValue(50);
        //解析模块参数信息
        runParameterPanel.createParameterElement(moduleElement);
        progressBar.setValue(60);
        //解析模块输入信息
        inputPanel.createParameterElement(moduleElement);
        progressBar.setValue(70);
        //解析模块输出信息
        outputPanel.createParameterElement(moduleElement);
        progressBar.setValue(80);
        //解析模块输出目录和前缀信息
        prefixPanel.createParameterElement(moduleElement);
        progressBar.setValue(90);

        //将生成的xml文件保存到指定目录下，文件名即模块名称
        boolean result = FileUtils.writeXmlFile(document, targetFile);
        if (result) {
            progressBar.setValue(100);
            JOptionPane.showMessageDialog(this,
                    Application.getString("moduleDesignerPanel.prompt1"));
        } else {
            JOptionPane.showMessageDialog(this,
                    Application.getString("moduleDesignerPanel.prompt2"));
        }
        progressBar.setVisible(false);
    }

    //选择一个要保存到的目录
    private File selectSavingDir() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle("保存模块到指定目录");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        File dir;
        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            dir = fileChooser.getSelectedFile();
        } else {
            return null;
        }
        File[] files = dir.listFiles((file) -> {
            if (file.isDirectory()) {
                return false;
            }
            return FilenameUtils.getBaseName(file.getPath()).equals(infoPanel.getModuleName());
        });
        if (files != null && files.length > 0) {
            System.out.println(files[0].getPath());
            option = JOptionPane.showConfirmDialog(this, "该目录下已存在同名模块配置文件，是否覆盖？");
            if (option == JOptionPane.YES_OPTION) {
                return dir;
            } else if (option == JOptionPane.NO_OPTION) {
                return selectSavingDir();
            } else {
                return null;
            }
        }
        return dir;
    }

    /**
     * 从文件中加载模块信息并展示在面板上
     */
    public void loadModuleInfo() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("moduleDesignerPanel.loadingTitle"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        int option = fileChooser.showOpenDialog(this);
        File file;
        if (option == JFileChooser.APPROVE_OPTION) {
            file = fileChooser.getSelectedFile();
        } else {
            return;
        }
        ModuleInfo moduleInfo = ModuleCollection.getModuleInfoByXmlFile(file);
        if (moduleInfo == null) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("moduleDesignerPanel.loadingError"));
            return;
        }
        //首先将各个面板数据清空，然后将当前模块信息设置给各个面板
        clearParameterInfo();
        infoPanel.setModuleInfo(moduleInfo);
        inputPanel.setModuleInfo(moduleInfo);
        outputPanel.setModuleInfo(moduleInfo);
        prefixPanel.setModuleInfo(moduleInfo);
        runParameterPanel.setModuleInfo(moduleInfo);
    }
}
