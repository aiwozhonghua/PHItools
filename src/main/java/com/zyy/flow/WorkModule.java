package com.zyy.flow;

import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteResultHandler;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.Executor;
import org.apache.commons.exec.PumpStreamHandler;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用于运行一个模块的抽象基类，所有要运行外部程序的模块均需要继承此类<br/>
 * 调用外部程序是以异步方式进行的，不阻塞进程，程序运行时产生的信息输出到控制台。
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/29
 */
public class WorkModule {
    //每个工作模块都有一个模块信息类
    protected ModuleInfo moduleInfo;

    //参数及执行器对象
    private CommandLine cmdLine;
    private final Executor executor = new DefaultExecutor();
    private final ExecuteWatchdog watchdog = new ExecuteWatchdog(Long.MAX_VALUE);
    //目标输出文件目录
    private Parameter outputDirParameter = null;
    private Parameter prefixParameter = null;

    //输入参数、输出的文件路径以及其他的参数
    protected final List<Parameter> inputedParameterList = new ArrayList<>();
    protected final List<Parameter> outputedParameterList = new ArrayList<>();
    private final List<Parameter> parameterList = new ArrayList<>();

    //用于标识是否正在运行
    protected boolean running = false;
    protected boolean runFailed = false;
    //事件监听器
    protected WorkListener workListener = null;

    /**
     * 构造方法，创建此类实例对象
     */
    public WorkModule(ModuleInfo moduleInfo) {
        if (moduleInfo == null) {
            System.err.println("创建工作模块时缺少模块信息！");
            throw new RuntimeException("创建工作模块失败！系统退出");
        }
        this.moduleInfo = moduleInfo;
        initParameters();

        cmdLine = new CommandLine(moduleInfo.getPath());
        PumpStreamHandler streamHandler = new PumpStreamHandler(System.out, System.err);
        executor.setStreamHandler(streamHandler);
        executor.setWatchdog(watchdog);
    }

    /**
     * 输入文件路径，每个模块都有自己的输入文件顺序，需要在指定的位置设置输入文件信息
     * @param input {@link String} 输入信息
     * @param index int 位于该模块的输入列表中的位置
     * @param extentName boolean 是否是扩展名
     * @return int 返回当前输入的索引
     */
    public int setInput(String input, int index, boolean extentName){
        Parameter parameter = inputedParameterList.get(index);
        if (extentName) {
            //如果是扩展名，表示这次的输入设置只是占位，告诉模块输入的格式，不是实际上的输入
            parameter.setDefaultValue(input);
        } else {
            parameter.setValue(input);
        }
        return index;
    }

    /**
     * 设置输出路径，输出路径会在基础路径加上当前模块的名称，便于区分各个模块的输出内容
     *
     * @param outputDir {@link String}
     * @param prefix {@link String}
     */
    public boolean setOutputDirAndPrefix(String outputDir, String prefix) {
        String dir = outputDir + File.separator + moduleInfo.getName();
        if (!FileUtils.createDir(dir)) {
            return false;
        }
        this.outputDirParameter.setValue(dir);
        this.prefixParameter.setValue(prefix);
        //当设置好输出目录和前缀后，可以生成该模块应该输出的文件路径
        for (Parameter parameter : this.outputedParameterList) {
            parameter.setValue(dir + File.separator + prefix + "." + parameter.getDefaultValue());
        }
        return true;
    }

    /**
     * 重置该模块的输出目录及前缀名称
     */
    public void resetOutputDirAndPrefix(){
        this.outputDirParameter.setValue(null);
        this.prefixParameter.setValue(null);
        //当设置好输出目录和前缀后，可以生成该模块应该输出的文件路径
        for (Parameter parameter : this.outputedParameterList) {
            parameter.setValue(null);
        }
    }

    /**
     * 清空模块的输入输出等信息，但设置的模块参数不变
     */
    public void clearIOInfo(){
        for (Parameter parameter : outputedParameterList) {
            parameter.setValue("");
        }
        for (Parameter parameter : inputedParameterList) {
            parameter.setValue("");
        }
        resetOutputDirAndPrefix();
    }

    /**
     * 返回指定输出头的值，即指定位置的输出文件全路径
     *
     * @param index int
     * @return {@link String}
     */
    public String getOutputValueByIndex(int index) {
        Parameter parameter = outputedParameterList.get(index);
        if (StringUtils.isEmpty(parameter.getValue())) {
            return parameter.getDefaultValue();
        } else {
            return parameter.getValue();
        }
    }

    /**
     * 给模块设置全部参数，包括输入输出及其他各项参数设置完成就可以开始运行了
     */
    public void setAllParameters() {
        //先设置输入和输出参数，然后设置其他各项参数
        List<Parameter> allParameters = new ArrayList<>(inputedParameterList);
        allParameters.add(outputDirParameter);
        allParameters.add(prefixParameter);
        allParameters.addAll(this.parameterList);

        cmdLine = new CommandLine(moduleInfo.getPath());
        for (Parameter parameter : allParameters) {
            if (parameter.isSelected()) {
                cmdLine.addArgument(parameter.getKey());
                if (parameter.isFlag()) {
                    cmdLine.addArgument(" ");
                } else {
                    cmdLine.addArgument(parameter.getValue());
                }
            }
        }
    }

    /**
     * 运行可执行程序
     */
    public void run() {
        //打印所有的参数
        System.out.println("current work directory: " + System.getProperty("user.dir"));
        System.out.println("module executable path: " + cmdLine.getExecutable());
        running = true;
        runFailed = false;
        ExecuteResultHandler resultHandler = new ExecuteResultHandler() {
            @Override
            public void onProcessComplete(int exitValue) {
                running = false;
                runFailed = false;
                //调用公共接口通知执行成功
                if (workListener != null) {
                    workListener.workComplement(WorkModule.this);
                }
            }

            @Override
            public void onProcessFailed(ExecuteException e) {
                running = false;
                runFailed = true;
                //当程序执行失败调用此方法
                if (workListener != null) {
                    workListener.workFailed(WorkModule.this, e);
                }
            }
        };
        try {
            executor.execute(cmdLine, resultHandler);
        } catch (IOException e) {
            running = false;
            runFailed = true;
            if (workListener != null) {
                workListener.workException(WorkModule.this, e);
            }
        }
    }

    /**
     * 停止程序的运行
     */
    public void stop() {
        if (watchdog.isWatching()) {
            watchdog.destroyProcess();
            watchdog.stop();
        }
        running = false;
    }

    //初始化参数信息，主要将ModuleInfo中的参数克隆到当前实例对象中
    //并利用参数默认值将其初始化
    protected void initParameters() {
        this.outputDirParameter = moduleInfo.getOutputDirParameter().clone();
        this.prefixParameter = moduleInfo.getPrefixParameter().clone();

        inputedParameterList.clear();
        for (Parameter parameter : moduleInfo.getInputList()) {
            Parameter newPara = parameter.clone();
            newPara.setSelected(true);
            inputedParameterList.add(newPara);
        }
        outputedParameterList.clear();
        for (Parameter parameter : moduleInfo.getOutputList()) {
            Parameter newPara = parameter.clone();
            newPara.setSelected(true);
            outputedParameterList.add(newPara);
        }
        parameterList.clear();
        for (Parameter parameter : moduleInfo.getParameterList()) {
            Parameter newPara = parameter.clone();
            newPara.setValue(newPara.getDefaultValue());
            parameterList.add(newPara);
        }
    }

    /**
     * 从指定的参数列表中将参数复原
     * @param parameters List<Parameter>
     */
    public void restoreParametersByTemplate(List<Parameter> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return;
        }
        parameterList.clear();
        for (Parameter parameter : parameters) {
            Parameter newPara = parameter.clone();
            newPara.setValue(newPara.getDefaultValue());
            parameterList.add(newPara);
        }
    }

    /**
     * 获取所有的参数列表
     * @return List<Parameter>
     */
    public List<Parameter> getParameterList() {
        return parameterList;
    }

    public List<Parameter> getInputedParameterList() {
        return inputedParameterList;
    }

    public List<Parameter> getOutputedParameterList() {
        return outputedParameterList;
    }

    public ModuleInfo getModuleInfo() {
        return moduleInfo;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isRunFailed() {
        return runFailed;
    }

    public void addWorkListener(WorkListener listener) {
        this.workListener = listener;
    }
}
