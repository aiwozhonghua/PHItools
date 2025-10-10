package com.zyy.flow;

import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.module.ArrowTemplate;
import com.zyy.view.module.ModuleTemplate;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 加载、初始化和保存管理所有的工作模块信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/20
 */
public class ModuleCollection {
    //模块信息集合
    public static final Map<String, ModuleInfo> moduleInfos = new LinkedHashMap<>();
    //将模块进行分类的集合
    public static final Map<String, List<ModuleInfo>> categoryModuleMap = new LinkedHashMap<>();
    //保存了所有工作流模板对象的集合
    public static final Map<String, WorkflowTemplate> templateMap = new HashMap<>();

    /**
     * 私有构造方法，不创建此类实例对象
     */
    private ModuleCollection() {

    }

    /**
     * 加载并初始化分类好所有的模块，包括系统自带的和用户加载的
     */
    public static void loadAllModules() {
        moduleInfos.clear();
        categoryModuleMap.clear();
        moduleInfos.putAll(loadSystemModules());
        //此处可以检查用户加载的模块名称是否和系统自带的重复，如果重复则不再录入
        Map<String, ModuleInfo> userModuleMap = loadUserModules();
        for (Map.Entry<String, ModuleInfo> entry : userModuleMap.entrySet()) {
            moduleInfos.putIfAbsent(entry.getKey(), entry.getValue());
        }
        //将所有的模块信息分门别类的放好
        for (ModuleInfo.ModuleType moduleType : ModuleInfo.ModuleType.moduleTypeList) {
            categoryModuleMap.put(moduleType.getName(), new ArrayList<>());
        }
        for (Map.Entry<String, ModuleInfo> entry : moduleInfos.entrySet()) {
            ModuleInfo moduleInfo = entry.getValue();
            categoryModuleMap.get(moduleInfo.getType().getName()).add(moduleInfo);
        }
    }

    /**
     * 加载所有的工作流模板信息
     */
    public static void loadAllWorkflowTemplates() {
        templateMap.clear();
        templateMap.putAll(loadSystemTemplates());
        templateMap.putAll(loadUserTemplates());
    }

    //加载系统自带的工作流模板
    private static Map<String, WorkflowTemplate> loadUserTemplates() {
        Map<String, WorkflowTemplate> templateMap = new LinkedHashMap<>();
        File rootDir = new File(Application.userWorkflowPath);
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            return templateMap;
        }
        File[] files = rootDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));
        if (files == null) {
            return templateMap;
        }
        for (File file : files) {
            parseTemplateXmlFile(file, templateMap);
        }
        return templateMap;
    }

    //加载用户自定义的工作流模板
    private static Map<String, WorkflowTemplate> loadSystemTemplates() {
        Map<String, WorkflowTemplate> templateMap = new LinkedHashMap<>();
        File[] templateFiles = getFileByDir("workflows");
        //逐一根据各个配置文件来生成模块信息对象
        if (templateFiles != null) {
            for (File file : templateFiles) {
                parseTemplateXmlFile(file, templateMap);
            }
        }
        return templateMap;
    }

    //从xml文件中解析工作流信息
    private static void parseTemplateXmlFile(File templateXmlFile, Map<String, WorkflowTemplate> templateMap) {
        SAXBuilder builder = new SAXBuilder();
        try {
            WorkflowTemplate template = new WorkflowTemplate();

            //解析xml文件
            Document document = builder.build(templateXmlFile);
            //获取根元素
            Element root = document.getRootElement();
            //从根元素中解析工作流模板的各项信息
            //获取基础信息
            String name = root.getChildText("name");
            String description = root.getChildText("description");
            template.setName(name);
            template.setDescription(description);

            //解析所有的模块信息
            Element modulesElement = root.getChild("modules");
            //获取所有的模块信息
            List<Element> moduleElementList = modulesElement.getChildren();
            for (Element moduleElement : moduleElementList) {
                //真正开始解析各个模块的信息
                String moduleName = moduleElement.getChildText("name").trim();
                String moduleX = moduleElement.getChildText("x").trim();
                String moduleY = moduleElement.getChildText("y").trim();
                String moduleIndex = moduleElement.getChildText("index").trim();
                //解析所有的参数信息
                Element parametersElement = moduleElement.getChild("parameters");
                List<Parameter> parameterList = parseParametersByElement(parametersElement);
                //从模块集合中获取符合该模块名称的模块信息对象
                if (moduleInfos.get(moduleName) == null) {
                    throw new Exception();
                }
                ModuleTemplate moduleTemplate = new ModuleTemplate();
                moduleTemplate.setModuleName(moduleName);
                moduleTemplate.setX(Integer.parseInt(moduleX));
                moduleTemplate.setY(Integer.parseInt(moduleY));
                moduleTemplate.setIndex(Integer.parseInt(moduleIndex));
                moduleTemplate.setParameterList(parameterList);
                //向该层加入这个模块对象
                template.getModuleTemplateList().add(moduleTemplate);
            }

            Element linkersElement = root.getChild("linkers");
            List<Element> linkerElementList = linkersElement.getChildren();
            for (Element linkerElement : linkerElementList) {
                //解析所有的连接
                int startModuleIndex = Integer.parseInt(linkerElement.getChildText("startModuleIndex").trim());
                int startIndex = Integer.parseInt(linkerElement.getChildText("startIndex").trim());
                int endModuleIndex = Integer.parseInt(linkerElement.getChildText("endModuleIndex").trim());
                int endIndex = Integer.parseInt(linkerElement.getChildText("endIndex").trim());

                ArrowTemplate linker = new ArrowTemplate();
                linker.setStartModuleIndex(startModuleIndex);
                linker.setStartIndex(startIndex);
                linker.setEndModuleIndex(endModuleIndex);
                linker.setEndIndex(endIndex);
                template.getArrowTemplateList().add(linker);
            }
            //如果执行到此没有问题，表示模板创建成功
            templateMap.put(name, template);
        } catch (Exception e) {
            System.err.println("解析工作流模板信息出错！");
            System.err.println(e.getLocalizedMessage());
            templateMap.clear();
        }
    }

    /**
     * 从系统中获取内置的各个工作模块
     *
     * @return {@link Map}<{@link String}, {@link WorkModule}>
     */
    public static Map<String, ModuleInfo> loadSystemModules() {
        Map<String, ModuleInfo> moduleInfoMap = new LinkedHashMap<>();
        File[] moduleFiles = getFileByDir("modules");
        //逐一根据各个配置文件来生成模块信息对象
        if (moduleFiles != null) {
            for (File file : moduleFiles) {
                parseModuleXmlFile(file, moduleInfoMap);
            }
        }
        return moduleInfoMap;
    }

    //从指定目录下返回所有的xml文件，首先从java resources文件夹下找，
    //如果java打包成jar包，则不能返回，要从程序的根目录下找
    private static File[] getFileByDir(String dirName) {
        File moduleDir;
        //读取系统的模块目录，找到所有的模块配置文件
        URL moduleDirURL = ModuleCollection.class.getResource("/" + dirName);
        if (moduleDirURL != null && !moduleDirURL.getFile().contains(".jar!")) {
            //如果url存在且不是从jar包中获取的，则可以从url中生成
            try {
                moduleDir = new File(moduleDirURL.toURI());
            } catch (Exception e) {
                return null;
            }
        } else {
            //如果从URL读取失败，则从当前程序运行的根目录下读取
            moduleDir = new File(System.getProperty("user.dir") + File.separator + dirName);
        }
        File[] files = null;
        if (moduleDir.exists() && moduleDir.isDirectory()) {
            files = moduleDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));
        }
        return files;
    }

    /**
     * 从用户自己安装的模块配置文件中获取各个工作模块
     *
     * @return {@link Map}<{@link String}, {@link WorkModule}>
     */
    public static Map<String, ModuleInfo> loadUserModules() {
        Map<String, ModuleInfo> moduleInfoMap = new LinkedHashMap<>();
        File rootDir = new File(Application.userModulesPath);
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            return moduleInfoMap;
        }
        File[] files = rootDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));
        if (files == null) {
            return moduleInfoMap;
        }
        for (File file : files) {
            parseModuleXmlFile(file, moduleInfoMap);
        }
        return moduleInfoMap;
    }

    /**
     * 从指定的xml文件中解析出模块信息对象
     *
     * @param moduleXmlFile {@link File}
     * @return {@link ModuleInfo}
     */
    public static ModuleInfo getModuleInfoByXmlFile(File moduleXmlFile) {
        if (moduleXmlFile == null) {
            return null;
        }
        Map<String, ModuleInfo> moduleInfoMap = new HashMap<>();
        parseModuleXmlFile(moduleXmlFile, moduleInfoMap);
        for (String key : moduleInfoMap.keySet()) {
            return moduleInfoMap.get(key);
        }
        return null;
    }

    //解析xml文件，获取各个工作模块对象
    private static void parseModuleXmlFile(File moduleXmlFile, Map<String, ModuleInfo> moduleInfoMap) {
        SAXBuilder builder = new SAXBuilder();
        try {
            //解析xml文件
            Document document = builder.build(moduleXmlFile);
            //获取根元素
            Element root = document.getRootElement();
            //获取所有的子元素
            List<Element> childElements = root.getChildren();
            for (Element element : childElements) {
                ModuleInfo moduleInfo = parseModuleInfoByElement(element);
                if (moduleInfo != null) {
                    moduleInfoMap.put(moduleInfo.getName(), moduleInfo);
                }
            }
        } catch (Exception e) {
            System.err.println("解析工作模块信息出错！");
            System.err.println(e.getLocalizedMessage());
            moduleInfoMap.clear();
        }
    }

    //解析模块信息的主节点，从里面获取所有的模块信息
    private static ModuleInfo parseModuleInfoByElement(Element element) {
        ModuleInfo moduleInfo = new ModuleInfo();

        try {
            String name = element.getName().trim();
            String type = element.getChildText("type").trim();
            String path = element.getChildText("path").trim();
            String version = element.getChildText("version").trim();
            String cite = element.getChildText("cite").trim();
            String description = element.getChildText("description").trim();

            moduleInfo.setName(name);
            moduleInfo.setType(ModuleInfo.ModuleType.getTypeByString(type));
            moduleInfo.setPath(path);
            moduleInfo.setVersion(version);
            moduleInfo.setCite(cite);
            moduleInfo.setDescription(description);
        } catch (Exception e) {
            return null;
        }

        //解析所有的参数
        List<Parameter> parameterList = parseParametersByElement(element.getChild("parameters"));
        moduleInfo.setParameterList(parameterList);
        //解析输入参数信息
        moduleInfo.setInputList(parseParametersByElement(element.getChild("inputs")));
        //解析输出文件格式信息
        moduleInfo.setOutputList(parseParametersByElement(element.getChild("outputs")));
        //解析输出目录和输出文件的前缀参数信息
        moduleInfo.setOutputDirParameter(parseParameterByElement(element.getChild("outputDir")));
        moduleInfo.setPrefixParameter(parseParameterByElement(element.getChild("prefix")));
        return moduleInfo;
    }

    //解析所有的参数信息
    private static List<Parameter> parseParametersByElement(Element element) {
        List<Parameter> parameterList = new ArrayList<>();

        List<Element> paraElementList = element.getChildren("parameter");
        for (Element paraElement : paraElementList) {
            Parameter parameter = parseParameterByElement(paraElement);
            if (parameter != null) {
                parameterList.add(parameter);
            }
        }
        return parameterList;
    }

    //解析一个参数信息
    private static Parameter parseParameterByElement(Element element) {
        if (element == null) {
            return null;
        }
        List<Element> childElements = element.getChildren();
        if (childElements == null || childElements.isEmpty()) {
            return null;
        }

        String key = null;
        String defaultValue = null;
        String description = null;
        boolean flag = false;
        String selectedValues = "";
        boolean selected = false;

        Element keyElement = element.getChild("key");
        Element defaultValueElement = element.getChild("defaultValue");
        Element descriptionElement = element.getChild("description");
        Element flagElement = element.getChild("flag");
        Element selectedValuesElement = element.getChild("selectedValues");
        Element selectedElement = element.getChild("selected");
        if (keyElement != null) {
            key = keyElement.getText().trim();
        }
        if (defaultValueElement != null) {
            defaultValue = defaultValueElement.getText().trim();
        }
        if (descriptionElement != null) {
            description = descriptionElement.getText().trim();
        }
        if (flagElement != null) {
            flag = flagElement.getText().trim().equals("true");
        }
        if (selectedValuesElement != null) {
            selectedValues = selectedValuesElement.getText().trim();
        }
        if (selectedElement != null) {
            selected = selectedElement.getText().trim().equals("true");
        }

        Parameter parameter = new Parameter();
        parameter.setKey(key);
        parameter.setDefaultValue(defaultValue);
        parameter.setDescription(description);
        parameter.setFlag(flag);
        String[] values = selectedValues.split(",");
        if (values.length == 1 && StringUtils.isEmpty(values[0])) {
            parameter.setSelectedValues(null);
        } else {
            parameter.setSelectedValues(values);
        }
        parameter.setSelected(selected);

        return parameter;
    }
}
