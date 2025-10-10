package com.zyy.view;

import com.zyy.utils.Application;
import com.zyy.utils.RunUtils;
import com.zyy.utils.StringUtils;
import com.zyy.view.designer.ModuleDesignerFrame;
import com.zyy.view.download.LoadPackagesFactory;
import com.zyy.view.file.FileTreatFrame;

import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

import org.apache.commons.exec.DefaultExecuteResultHandler;

/**
 * 程序的菜单栏
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/3 15:50
 */
public class MainMenuBar extends JMenuBar implements ActionListener {

    private final MainFrame mainFrame;

    private final JMenu fileMenu;
    private final JMenuItem openMenuItem;
    private final JMenuItem exitMenuItem;

    private final JMenu browseMenu;
    private final JMenuItem genomeMenuItem;

    private final JMenu viewMenu;
    private final JMenuItem consoleItem;

    private final JMenu toolMenu;
    private final JMenuItem mergeItem;
    private final JMenuItem fastQCItem;
    private final JMenuItem bandageItem;
    private final JMenuItem easyfigItem;
    private final JMenuItem mauveItem;
    private final JMenuItem pymolItem;
    private final JMenuItem polyItem;
    private final JMenuItem genoCompassItem;

    private final JMenu helpMenu;
    private final JMenuItem loadModulesByIntentItem;
    private final JMenuItem createPluginItem;
    private final JMenuItem installPluginItem;
    private final JMenuItem languageItem;
    private final JMenuItem helpItem;
    private final JMenuItem aboutItem;


    /**
     * 构造方法，创建此类实例对象
     */
    public MainMenuBar(MainFrame mainFrame) {
        super();
        this.mainFrame = mainFrame;

        fileMenu = new JMenu(Application.getString("mainMenuBar.file"));
        openMenuItem = new ActionMenuItem(Application.getString("mainMenuBar.open"), "打开", this);
        exitMenuItem = new ActionMenuItem(Application.getString("mainMenuBar.exit"), "退出", this);
        fileMenu.add(openMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitMenuItem);
        this.add(fileMenu);

        browseMenu = new JMenu(Application.getString("mainMenuBar.browse"));
        genomeMenuItem = new ActionMenuItem(Application.getString("mainMenuBar.genome"), "基因组", this);
        browseMenu.add(genomeMenuItem);
        this.add(browseMenu);

        viewMenu = new JMenu(Application.getString("mainMenuBar.view"));
        consoleItem = new ActionMenuItem(Application.getString("mainMenuBar.console"), "控制台", this);
        viewMenu.add(consoleItem);
        this.add(viewMenu);

        toolMenu = new JMenu(Application.getString("mainMenuBar.tool"));
        mergeItem = new ActionMenuItem(Application.getString("mainMenuBar.merge"), "文件批处理", this);
        fastQCItem = new ActionMenuItem(Application.getString("mainMenuBar.fastQC"), "fastQC", this);
        bandageItem = new ActionMenuItem(Application.getString("mainMenuBar.bandage"), "Bandage", this);
        easyfigItem = new ActionMenuItem(Application.getString("mainMenuBar.easyfig"), "Easyfig", this);
        mauveItem = new ActionMenuItem(Application.getString("mainMenuBar.mauve"), "Mauve", this);
        pymolItem = new ActionMenuItem(Application.getString("mainMenuBar.pymol"), "PyMol", this);
        genoCompassItem = new ActionMenuItem(Application.getString("mainMenuBar.GenoCompass"), "GenoCompass", this);
        polyItem = new ActionMenuItem(Application.getString("mainMenuBar.polyFinder"), "PolyFinder", this);

        toolMenu.add(mergeItem);
        toolMenu.addSeparator();
        toolMenu.add(fastQCItem);
        toolMenu.add(bandageItem);
        toolMenu.add(mauveItem);
        toolMenu.add(easyfigItem);
        toolMenu.add(genoCompassItem);
        toolMenu.add(genomeMenuItem);
        toolMenu.addSeparator();
        toolMenu.add(polyItem);
        toolMenu.addSeparator();
        toolMenu.add(pymolItem);
        this.add(toolMenu);

        helpMenu = new JMenu(Application.getString("mainMenuBar.help"));
        loadModulesByIntentItem = new ActionMenuItem(Application.getString("mainMenuBar.loadModulesByIntent"), "加载模块资源包", this);
        createPluginItem = new ActionMenuItem(Application.getString("mainMenuBar.createPlugin"), "自定义模块", this);
        installPluginItem = new ActionMenuItem(Application.getString("mainMenuBar.installPlugin"), "安装模块", this);
        languageItem = new ActionMenuItem(Application.getString("mainMenuBar.language"), "语言", this);
        helpItem = new ActionMenuItem(Application.getString("mainMenuBar.help"), "帮助", this);
        aboutItem = new ActionMenuItem(Application.getString("mainMenuBar.about"), "关于", this);
        helpMenu.add(loadModulesByIntentItem);
        helpMenu.addSeparator();
        helpMenu.add(createPluginItem);
        helpMenu.add(installPluginItem);
        helpMenu.addSeparator();
        helpMenu.add(languageItem);
        helpMenu.addSeparator();
        helpMenu.add(helpItem);
        helpMenu.add(aboutItem);
        this.add(helpMenu);
    }

    /**
     * 更新UI界面的语言文本
     */
    public void updateUILanguage() {
        fileMenu.setText(Application.getString("mainMenuBar.file"));
        openMenuItem.setText(Application.getString("mainMenuBar.open"));
        exitMenuItem.setText(Application.getString("mainMenuBar.exit"));

        browseMenu.setText(Application.getString("mainMenuBar.browse"));
        genomeMenuItem.setText(Application.getString("mainMenuBar.genome"));

        viewMenu.setText(Application.getString("mainMenuBar.view"));
        consoleItem.setText(Application.getString("mainMenuBar.console"));

        toolMenu.setText(Application.getString("mainMenuBar.tool"));
        mergeItem.setText(Application.getString("mainMenuBar.merge"));
        fastQCItem.setText(Application.getString("mainMenuBar.fastQC"));
        bandageItem.setText(Application.getString("mainMenuBar.bandage"));
        easyfigItem.setText(Application.getString("mainMenuBar.easyfig"));
        mauveItem.setText(Application.getString("mainMenuBar.mauve"));
        pymolItem.setText(Application.getString("mainMenuBar.pymol"));
        polyItem.setText(Application.getString("mainMenuBar.polyFinder"));
        genoCompassItem.setText(Application.getString("mainMenuBar.GenoCompass"));

        helpMenu.setText(Application.getString("mainMenuBar.help"));
        loadModulesByIntentItem.setText(Application.getString("mainMenuBar.loadModulesByIntent"));
        createPluginItem.setText(Application.getString("mainMenuBar.createPlugin"));
        installPluginItem.setText(Application.getString("mainMenuBar.installPlugin"));
        languageItem.setText(Application.getString("mainMenuBar.language"));
        helpItem.setText(Application.getString("mainMenuBar.help"));
        aboutItem.setText(Application.getString("mainMenuBar.about"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "打开" -> System.out.println("打开");
            case "退出" -> mainFrame.exitSystem();
            case "基因组" -> openGenome();
            case "控制台" -> ConsoleFrame.showConsole();
            case "加载模块资源包" -> LoadPackagesFactory.loadPackages();
            case "自定义模块" -> openModuleDesigner();
            case "安装模块" -> installModule();
            case "语言" -> showLanguageDialog();
            case "帮助" -> showHelpDialog();
            case "关于" -> showAboutDialog();
            case "文件批处理" -> new FileTreatFrame();
            case "fastQC" ->
                    RunUtils.runCmd("./modules/tools/FastQC/fastqc", null, new DefaultExecuteResultHandler());
            case "Bandage" ->
                    RunUtils.runCmd("./modules/tools/bandage/AppRun", null, new DefaultExecuteResultHandler());
            case "Easyfig" ->
                    RunUtils.runCmd("./modules/tools/Easyfig/Easyfig", null, new DefaultExecuteResultHandler());
            case "Mauve" ->
                    RunUtils.runCmd("./modules/tools/mauve/mauve", null, new DefaultExecuteResultHandler());
            case "PyMol" ->
                    RunUtils.runCmd("./modules/tools/pymol/pymol.sh", null, new DefaultExecuteResultHandler());
            case "GenoCompass" ->
                RunUtils.runCmd("./modules/tools/GenoCompass/GenoCompass.sh", null, new DefaultExecuteResultHandler());
            case "PolyFinder" ->
                    RunUtils.runCmd("./modules/tools/PolyFinder/PolyFinder.sh", new String[]{"-ui"}, new DefaultExecuteResultHandler());
        }
    }

    //展示关于对话框
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(mainFrame, Application.getString("mainMenuBar.about.message"), Application.getString("mainMenuBar.about"), JOptionPane.INFORMATION_MESSAGE);
    }

    //展示帮助对话框
    private void showHelpDialog() {
        JOptionPane.showMessageDialog(mainFrame, Application.getString("mainMenuBar.help.message"), Application.getString("mainMenuBar.help"), JOptionPane.INFORMATION_MESSAGE);
    }

    //展示语言选择对话框
    private void showLanguageDialog() {
        boolean result = true;
        String string = Application.getString("mainMenuBar.language.items");
        if (!StringUtils.isEmpty(string)) {
            String[] items = string.split(",");
            //默认选中的是中文
            int selectedIndex = 0;
            if (items.length == 2) {
                String language = Application.resourceBundle.getLocale().getLanguage();
                if (!Locale.CHINA.getLanguage().equals(language)) {
                    //如果当前不是中文，则默认选中的是英文
                    selectedIndex = 1;
                }
                int index = JOptionPane.showOptionDialog(mainFrame, Application.getString("mainMenuBar.language.message"), Application.getString("mainMenuBar.language"), JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, items, items[selectedIndex]);
                if (index != JOptionPane.CLOSED_OPTION && index != selectedIndex) {
                    //如果用户选择了语言，且不是当前程序的语言，则进行切换
                    result = Application.changeLanguage(index == 0 ? Locale.CHINA : Locale.ENGLISH);
                    if (result) {
                        mainFrame.updateUILanguage();
                    }
                }
            } else {
                result = false;
            }
        } else {
            result = false;
        }
        if (!result) {
            JOptionPane.showMessageDialog(mainFrame, Application.getString("mainMenuBar.language.error"), Application.getString("error"), JOptionPane.ERROR_MESSAGE);
        }
    }

    //向系统中安装模块
    private void installModule() {
        mainFrame.loadModule();
    }

    /**
     * 打开模块设计器
     */
    private void openModuleDesigner() {
        new ModuleDesignerFrame();
    }

    //打开一个基因组文件并在主窗口中进行展示
    private void openGenome() {
        mainFrame.openGenome();
    }
}
