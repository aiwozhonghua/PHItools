package com.zyy.utils;

import com.zyy.flow.Dependency;
import org.apache.commons.io.FileUtils;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import javax.swing.*;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * 与应用有关的全局设置类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public class Application {

    //系统相关配置等文件的根目录
    private static final String userDirPath = System.getProperty("user.home") + File.separator + "BioAnaPlatform";
    /**
     * 系统的工作目录
     */
    public static String workDirPath = userDirPath + File.separator + "workspace";
    //配置文件目录
    private static final String configFilePath = userDirPath + File.separator + "config.xml";
    //用户自定义的模块的配置文件目录
    public static final String userModulesPath = userDirPath + File.separator + "modules";
    //用户自定义的工作流模板文件目录
    public static final String userWorkflowPath = userDirPath + File.separator + "workflows";
    //系统的安装目录
//    public static final String systemDirPath = userDirPath;//System.getProperty("user.dir");
    public static final String systemDirPath = System.getProperty("user.dir");
    public static final String systemModulesPath = systemDirPath + File.separator + "modules";
    public static final String systemModulesBinariesPath = systemModulesPath + File.separator + "binaries";
    public static final String systemWorkflowPath = systemDirPath + File.separator + "workflows";

    /**
     * 全局字体，该字体为程序自带的字体文件并且已经向系统中进行了注册
     */
    public static final String GLOBAL_FONT_NAME = "bio.ttf";

    /**
     * 程序的地区语言，默认为本地区域
     */
    public static ResourceBundle resourceBundle = null;

    /**
     * 整个系统公用的文件选择器，<br/>
     * 文件选择器对象的创建也比较费时间，因此在启动程序时就创建一个公用的
     */
    public static JFileChooser fileChooser = null;

    static {
        Font customFont = null;
        try {
            customFont = Font.createFont(Font.TRUETYPE_FONT,
                    Objects.requireNonNull(Application.class.getClassLoader().getResourceAsStream("bio.ttf")));
        } catch (FontFormatException | IOException _) {
            //todo
        }
        // 初始化字体
        if (customFont != null) {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customFont);
        }
    }

    /**
     * 切换语言，如果locale为null或者既不是中文也不是英文，则不做处理
     *
     * @param locale {@link Locale}
     */
    public static boolean changeLanguage(Locale locale) {
        if (locale == null) {
            return false;
        }
        String language = locale.getLanguage();
        if (Locale.CHINA.getLanguage().equals(language) ||
                Locale.ENGLISH.getLanguage().equals(language)) {
            try {
                resourceBundle = ResourceBundle.getBundle("UITextResources", locale);
            } catch (Exception _) {
                return false;
            }
            //将系统的默认语言环境也设置为指定的语言
            Locale.setDefault(locale);
            JOptionPane.setDefaultLocale(Locale.getDefault());
            //如果切换成功,则将切换后的语言保存到设置中
            writeConfig("language", locale.getLanguage());
        } else {
            return false;
        }
        return true;
    }

    /**
     * 从语言集中获取文本
     * @param key {@link String}
     * @return text {@link String}
     */
    public static String getString(String key){
        if (resourceBundle == null || key == null) {
            return "";
        }
        return resourceBundle.getString(key);
    }

    /**
     * 初始化文件选择器
     */
    public static void initSystemComponent() {
        if (fileChooser == null) {
            fileChooser = new JFileChooser();
        }
        ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
    }

    /**
     * 初始化系统配置
     */
    public static boolean initSystemConfig() {
        //1.配置系统相关目录
        File sysDir = new File(userDirPath);
        if (!sysDir.exists() || !sysDir.isDirectory()) {
            sysDir.mkdirs();
        }
        File workDir = new File(workDirPath);
        if (!workDir.exists() || !workDir.isDirectory()) {
            workDir.mkdirs();
        }
        File userModuleDir = new File(userModulesPath);
        if (!userModuleDir.exists() || !userModuleDir.isDirectory()) {
            userModuleDir.mkdirs();
        }
        File userWorkflowDir = new File(userWorkflowPath);
        if (!userWorkflowDir.exists() || !userWorkflowDir.isDirectory()) {
            userWorkflowDir.mkdirs();
        }

        //2.查看系统目录下是否存在配置文件，如果不存在，则将系统自带的初始配置文件放到配置目录下面
        checkConfigFile();

        //3.根据配置查找用户自己最后定义的工作目录，如果不存在或没配置，则使用系统默认的
        String userWorkSpace = getWorkSpaceByConfig();
        if (userWorkSpace != null) {
            workDirPath = userWorkSpace;
        }
        //4.配置语言
        Locale locale = getSavedLanguage();
        return changeLanguage(locale);
    }

    //检查配置文件是否存在，如果不存在，则创建
    private static void checkConfigFile() {
        File configFile = new File(configFilePath);
        if (!configFile.exists()) {
            URL url = Application.class.getResource("/config.xml");
            if (url == null) {
                return;
            }
            try {
                FileUtils.copyFileToDirectory(new File(url.getFile()),
                        new File(userDirPath), true);
            } catch (IOException _) {
            }
        }
    }

    //获取用户自己设置的语言，如果没有设置，或者设置的语言不是中文，都自动转换为英文
    private static Locale getSavedLanguage(){
        Locale locale = Locale.getDefault();
        String language = getConfigValue("language");
        if (!StringUtils.isEmpty(language)) {
            locale = Locale.of(language);
        }
        language = locale.getLanguage();
        if (Locale.CHINA.getLanguage().equals(language)) {
            return Locale.CHINA;
        } else {
            return Locale.ENGLISH;
        }
    }

    /**
     * 检查应用所需要的所有依赖关系，如果所需依赖在系统中没有安装，则进行提示
     *
     * @return Map<String, List < Dependency>>
     */
    public static Map<String, List<Dependency>> checkDependencies() throws Exception {
        Map<String, List<Dependency>> map = new HashMap<>();
        map.put("warning", new ArrayList<>());
        map.put("error", new ArrayList<>());
        //从文件中解析所有的依赖信息，然后逐一运行各个依赖的命令，如果返回的版本信息与预设一致，表明该依赖存在
        List<Dependency> dependencyList = parseDependenciesByXml();
        for (Dependency dependency : dependencyList) {
            //逐一运行各个依赖，然后检查结果是否与版本信息一致
            try {
                String[] cmds = dependency.getCmd().split(" ");
                String[] args = null;
                if (cmds.length > 1) {
                    args = new String[cmds.length - 1];
                    System.arraycopy(cmds, 1, args, 0, cmds.length - 1);
                }
                String result = RunUtils.runCmd(cmds[0], args);
                if (!result.contains(dependency.getVersion())) {
                    //如果输出结果中不包含版本信息，表示版本信息不一致，需要提示
                    map.get("warning").add(dependency);
                }
            } catch (IOException e) {
                //当前运行出错，表示命令无法正常执行，即可能依赖不存在
                map.get("error").add(dependency);
            }
        }
        return map;
    }

    //从系统的文件中解析所有的依赖关系，并封装为Dependency对象
    private static List<Dependency> parseDependenciesByXml() throws Exception {
        File dependenciesFile;
        URL url = Application.class.getResource("/modules/dependencies.xml");
        if (url != null && !url.getFile().contains(".jar!")) {
            dependenciesFile = new File(url.toURI());
        } else {
            dependenciesFile = new File(
                    System.getProperty("user.dir") + File.separator +
                            "modules" + File.separator + "dependencies.xml");
        }
        if (!dependenciesFile.exists()) {
            throw new Exception("相关依赖配置信息文件不存在，请重新下载安装该软件\n" +
                    "The dependent configuration file does not exist. Please download and install the software again\n");
        }

        List<Dependency> dependencyList = new ArrayList<>();

        SAXBuilder builder = new SAXBuilder();
        try {
            //解析xml文件
            Document document = builder.build(dependenciesFile);
            //获取根元素
            Element root = document.getRootElement();
            //获取所有的子元素
            List<Element> childElements = root.getChildren();
            for (Element element : childElements) {
                Dependency dependency = parseDependencyByElement(element);
                if (dependency == null) {
                    throw new Exception("依赖配置信息文件不正确，请重新下载安装该软件");
                } else {
                    dependencyList.add(dependency);
                }
            }
        } catch (Exception e) {
            System.err.println("解析依赖配置信息出错！");
            System.err.println(e.getLocalizedMessage());
            throw new Exception("依赖配置信息文件不正确，请重新下载安装该软件");
        }
        return dependencyList;
    }

    //解析具体的一个依赖信息
    private static Dependency parseDependencyByElement(Element element) {
        if (element == null) {
            return null;
        }
        String name = element.getChildText("name");
        String cmd = element.getChildText("cmd");
        String version = element.getChildText("version");
        String description = element.getChildText("description");
        if (name == null || cmd == null || version == null || description == null) {
            return null;
        }
        Dependency dependency = new Dependency();
        dependency.setName(name.trim());
        dependency.setCmd(cmd);
        dependency.setVersion(version.trim());
        dependency.setDescription(description.trim());
        return dependency;
    }

    /**
     * 设置自定义的工作目录
     *
     * @param path {@link String}
     * @return boolean
     */
    public static boolean setWorkSpace(String path) {
        if (path == null) {
            return true;
        }
        boolean result = writeConfig("workspace", path);
        if (result) {
            //如果写入成功
            //写入成功后将当前工作目录变量指向新的目录
            workDirPath = path;
        }
        return result;
    }

    //从配置文件中获取用户定义的工作目录，如果不存在，则返回null
    private static String getWorkSpaceByConfig() {
        return getConfigValue("workspace");
    }

    //向配置文件中的指定节点中写入数据
    private static boolean writeConfig(String key, String value){
        if (StringUtils.isEmpty(key)) {
            return true;
        }
        if (StringUtils.isEmpty(value)) {
            value = "";
        }

        File file = new File(configFilePath);
        SAXBuilder builder = new SAXBuilder();
        try {
            Document document = builder.build(file);
            Element root = document.getRootElement();
            Element workElement = root.getChild(key);
            workElement.setText(value);
            //更新节点后，将更新后的xml重新写入文件中
            XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
            xmlOutputter.output(document, new FileWriter(configFilePath));
        } catch (JDOMException | IOException | NullPointerException e) {
            return false;
        }
        return true;
    }

    //从配置文件的指定节点中读取配置值
    private static String getConfigValue(String key){
        String value = null;
        if (StringUtils.isEmpty(key)) {
            return value;
        }
        File file = new File(configFilePath);
        SAXBuilder builder = new SAXBuilder();
        try {
            Document document = builder.build(file);
            Element root = document.getRootElement();
            Element workElement = root.getChild(key);
            value = workElement.getText();
            if (StringUtils.isEmpty(value)) {
                value = null;
            }
        } catch (JDOMException | IOException | NullPointerException _) {
        }
        return value;
    }
}
