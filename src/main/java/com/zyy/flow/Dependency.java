package com.zyy.flow;

/**
 * 依赖信息的封装类。模块运行时所需要的相关依赖
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/16 10:34
 */
public class Dependency {
    //所需依赖的名称
    private String name;
    //检查该依赖时需要运行的命令
    private String cmd;
    //所需要的依赖的版本信息
    private String version;
    //描述信息，可没有
    private String description;

    /**
     * 构造方法，创建此类实例对象
     */
    public Dependency(){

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCmd() {
        return cmd;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    @Override
    public String toString() {
        return "Dependency{" +
                "name='" + name + '\'' +
                ", cmd='" + cmd + '\'' +
                ", version='" + version + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
