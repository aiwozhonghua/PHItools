package com.zyy.flow;

import java.util.ArrayList;
import java.util.List;

/**
 * 模块信息，如名称，版本，引用，参数，输入，输出等信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public class ModuleInfo {
    private ModuleType type;
    private String name;
    private String path;
    private String version;
    private String cite;
    private String description;
    private List<Parameter> parameterList = new ArrayList<>();

    private List<Parameter> inputList = new ArrayList<>();
    private List<Parameter> outputList = new ArrayList<>();
    private Parameter outputDirParameter, prefixParameter;

    public ModuleInfo() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getCite() {
        return cite;
    }

    public void setCite(String cite) {
        this.cite = cite;
    }

    public List<Parameter> getParameterList() {
        return parameterList;
    }

    public void setParameterList(List<Parameter> parameterList) {
        this.parameterList = parameterList;
    }

    public ModuleType getType() {
        return type;
    }

    public void setType(ModuleType type) {
        this.type = type;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<Parameter> getInputList() {
        return inputList;
    }

    public void setInputList(List<Parameter> inputList) {
        this.inputList = inputList;
    }

    public List<Parameter> getOutputList() {
        return outputList;
    }

    public void setOutputList(List<Parameter> outputList) {
        this.outputList = outputList;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Parameter getOutputDirParameter() {
        return outputDirParameter;
    }

    public void setOutputDirParameter(Parameter outputDirParameter) {
        this.outputDirParameter = outputDirParameter;
    }

    public Parameter getPrefixParameter() {
        return prefixParameter;
    }

    public void setPrefixParameter(Parameter prefixParameter) {
        this.prefixParameter = prefixParameter;
    }

    @Override
    public String toString() {
        return "ModuleInfo{" +
                "type=" + type +
                ", name='" + name + '\'' +
                ", path='" + path + '\'' +
                ", version='" + version + '\'' +
                ", cite='" + cite + '\'' +
                ", description='" + description + '\'' +
                ", parameterList=" + parameterList +
                ", inputList=" + inputList +
                ", outputList=" + outputList +
                ", outputDirParameter=" + outputDirParameter +
                ", prefixParameter=" + prefixParameter +
                '}';
    }

    /**
     * 所有模块的分类
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/10/30
     */
    public enum ModuleType {
        header("moduleType.header", 0),
        qc("moduleType.qc", 1),
        assemble("moduleType.assemble", 2),
        annotate("moduleType.annotate", 3),
        variation("moduleType.variation", 4),
        visualize("moduleType.visualize", 5),
        structure("moduleType.structure", 6),
        function("moduleType.function", 7),
        alignment("moduleType.alignment", 8),
        other("moduleType.other", 9);

        public static final List<ModuleType> moduleTypeList = new ArrayList<>();
        static {
            moduleTypeList.add(header);
            moduleTypeList.add(qc);
            moduleTypeList.add(assemble);
            moduleTypeList.add(annotate);
            moduleTypeList.add(variation);
            moduleTypeList.add(visualize);
            moduleTypeList.add(structure);
            moduleTypeList.add(function);
            moduleTypeList.add(alignment);
            moduleTypeList.add(other);
        }

        private final String name;
        private final int type;

        ModuleType(String name, int type) {
            this.name = name;
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public int getType() {
            return type;
        }

        /**
         * 根据字符串返回对应的模块类型枚举对象
         * @param string {@link String}
         * @return {@link ModuleType}
         */
        public static ModuleType getTypeByString(String string) {
            for (ModuleType moduleType : moduleTypeList) {
                if (moduleType.name.equals(string)) {
                    return moduleType;
                }
            }
            return other;
        }

        /**
         * 获取所有的模块类型字符串，不包括输入和输出
         * @return String[] {@link String}
         */
        public static String[] getModuleTypes(){
            String[] strings = new String[moduleTypeList.size() - 1];
            for (int i = 1; i < moduleTypeList.size(); i++) {
                strings[i-1] = moduleTypeList.get(i).getName();
            }
            return strings;
        }
    }
}
