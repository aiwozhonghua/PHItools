package com.zyy.flow;

import com.zyy.utils.Application;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.io.FilenameUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流程，当启动工作流程后，会根据设定的顺序逐一执行完所有模块
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/29
 */
public class Workflow {
    private WorkModule runningModule = null;
    private WorkFlowListener workFlowListener = null;

    //在工作流程中保存各个模块的运行关系，并对各个模块按照输入输出排好执行顺序，然后逐一执行
    private final List<List<WorkModule>> moduleList = new ArrayList<>();
    private final List<WorkModuleLinker> linkerList = new ArrayList<>();

    //是否放弃
    private boolean running = false;
    //每个批次的前缀
    private final List<String> batchPrefixList = new ArrayList<>();
    private final Map<String, Integer> prefixMap = new HashMap<>();

    /**
     * 构造方法，创建此类实例对象
     */
    public Workflow() {

    }

    /**
     * 添加模块，并且按照层级进行排列，如果一个模块有多个层级，则保留层级最高的。<br/>
     * 如原来在第二层，要插入的新的是第四层，则保留第四层，将其从第三层移除
     *
     * @param module       {@link Workflow}
     * @param parentModule {@link Workflow}
     * @return boolean
     */
    public boolean addModule(WorkModule module, WorkModule parentModule) {
        int newLayer = -1;
        int oldLayer = -1;
        //查找待插入模块在第几层
        for (int i = 0; i < moduleList.size(); i++) {
            List<WorkModule> modules = moduleList.get(i);
            if (modules.contains(module)) {
                oldLayer = i;
                break;
            }
        }
        //确定新插入的是第几层
        List<WorkModule> modules = null;
        if (parentModule == null) {
            //如果没有父模块，表示在第一梯队
            if (moduleList.isEmpty()) {
                moduleList.add(new ArrayList<>());
            }
            modules = moduleList.getFirst();
            newLayer = 0;
        } else {
            //如果有父模块，则要找到父模块所在的梯队，然后插入到下一梯队
            boolean success = false;
            for (int i = 0; i < moduleList.size(); i++) {
                for (WorkModule existParentModule : moduleList.get(i)) {
                    if (parentModule == existParentModule) {
                        //如果两个模块相同，则找到了梯队
                        if ((i + 1) >= moduleList.size()) {
                            moduleList.add(new ArrayList<>());
                        }
                        modules = moduleList.get(i + 1);
                        newLayer = i + 1;
                        success = true;
                        break;
                    }
                }
                if (success) {
                    break;
                }
            }
        }
        if (modules != null) {
            //表示找到
            if (oldLayer > -1) {
                if (oldLayer < newLayer) {
                    //如果原来的层级比较低，则将原来的移除，并换入最新的
                    //相反，如果原来的层级比当前的层级还高，则当前的不必再加入
                    moduleList.get(oldLayer).remove(module);
                    modules.add(module);
                }
            } else {
                //如果原来就不包含该模块，则直接添加到新层级中
                modules.add(module);
            }
            return true;
        } else {
            return false;
        }
    }

    /**
     * 添加模块之间连接器
     *
     * @param linker {@link WorkModuleLinker}
     */
    public void addLinker(WorkModuleLinker linker) {
        this.linkerList.add(linker);
    }

    /**
     * 初始化各个模块的输入输出信息
     *
     * @return boolean
     */
    public boolean initModuleIOs() {
        boolean result = true;
        String batchPrefix = batchPrefixList.getLast();
        String dirPath = WorkflowManager.getInstance().getWorkDir() +
                File.separator + batchPrefix;
        //需要个map来管理单批次中如果有重复模块的问题
        Map<String, Integer> repeatModuleMap = new HashMap<>();
        for (List<WorkModule> modules : moduleList) {
            for (WorkModule module : modules) {
                String name = module.getModuleInfo().getName();
                boolean needNum = false;
                if (!repeatModuleMap.containsKey(name)) {
                    repeatModuleMap.put(name, 1);
                } else {
                    //否则就是该流程中包含多个相同模块
                    repeatModuleMap.replace(name, repeatModuleMap.get(name) + 1);
                    needNum = true;
                }
                String prefix = batchPrefix + "." + name + (needNum ? repeatModuleMap.get(name) : "");
                result = module.setOutputDirAndPrefix(dirPath, prefix);
                if (!result) {
                    break;
                }
            }
        }
        if (!result) {
            //如果不成功，则重置已经成功设置了输出和前缀的模块
            for (List<WorkModule> modules : moduleList) {
                for (WorkModule module : modules) {
                    module.resetOutputDirAndPrefix();
                }
            }
        } else {
            //根据模块之间的链接信息对每个模块设置其输入头
            for (WorkModuleLinker linker : linkerList) {
                WorkModule startModule = linker.getStartModule();
                WorkModule endModule = linker.getEndModule();
                String targetValue = startModule.getOutputValueByIndex(linker.getStartIndex());
                endModule.setInput(targetValue, linker.getEndIndex(), false);
            }
        }
        return result;
    }

    /**
     * 设置各个运行模块的总体参数信息
     */
    public void initModuleParameters() {
        for (List<WorkModule> modules : moduleList) {
            for (WorkModule module : modules) {
                module.setAllParameters();
            }
        }
    }

    /**
     * 启动工作流
     */
    public void start() {
        running = true;
        runningModule = null;
        batchPrefixList.clear();
        prefixMap.clear();
        //开始工作流的运行
        if (workFlowListener != null) {
            workFlowListener.workFlowStarted();
        }

        //检查是单次分析流程还是批次分析流程
        WorkModule inputModule = moduleList.getFirst().getFirst();
        if (inputModule == null) {
            if (workFlowListener != null) {
                workFlowListener.workFlowException(new Exception(Application.getString("workflow.error1")));
            }
            running = false;
            return;
        }
        if (!(inputModule instanceof InputHeaderModule)) {
            if (workFlowListener != null) {
                workFlowListener.workFlowException(new Exception(Application.getString("workflow.error2")));
            }
            running = false;
            return;
        }

        if (inputModule instanceof BatchInputHeaderModule batchInputHeaderModule) {
            //批量化的流程分析
            //此时应该将迭代批次的列表索引等进行复位，否则，想再次执行时会发现已经执行到底了
            batchInputHeaderModule.resetBatchIndex();
            new Thread(() -> {
                while (batchInputHeaderModule.hasNext() && running) {
                    batchInputHeaderModule.next();
                    setBatchPrefix(batchInputHeaderModule);
                    if (workFlowListener != null) {
                        workFlowListener.batchFlowStarted();
                    }
                    startSingleFlow();
                    while (runningModule != null) {
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                //执行到此，表示运行结束
                running = false;
            }).start();
        } else {
            //单次的流程分析
            setBatchPrefix((InputHeaderModule) inputModule);
            new Thread(() -> {
                startSingleFlow();
                while (runningModule != null) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                //执行到此，表示运行结束
                running = false;
            }).start();
        }
    }

    //单次分析流的运行
    private void startSingleFlow() {
        //由于线程创建和启动等会有一定的延时，因此在每次启动线程进行分析前，
        //先对runningModule引用进行赋值，防止线程还没运行起来，
        //但主线程后面已经开始判断runningModule是否为空了
        runningModule = moduleList.getFirst().getFirst();
        boolean result = initModuleIOs();
        if (result) {
            initModuleParameters();
        } else {
            if (workFlowListener != null) {
                workFlowListener.workFlowException(new Exception("初始化输入输出参数失败"));
            }
            runningModule = null;
            running = false;
            return;
        }
        new Thread(() -> {
            for (List<WorkModule> modules : moduleList) {
                for (WorkModule module : modules) {
                    if (!running) {
                        if (workFlowListener != null) {
                            workFlowListener.workFlowAbandon();
                        }
                        return;
                    }
                    runningModule = module;
                    runningModule.addWorkListener(new WorkListener() {
                        @Override
                        public void workComplement(WorkModule module) {
                            //当前模块工作完成
                            if (workFlowListener != null) {
                                workFlowListener.moduleCompleted(module);
                            }
                        }

                        @Override
                        public void workFailed(WorkModule module, ExecuteException e) {
                            if (workFlowListener != null) {
                                workFlowListener.moduleFailed(module, e);
                            }
                        }

                        @Override
                        public void workException(WorkModule module, IOException e) {
                            if (workFlowListener != null) {
                                workFlowListener.moduleException(module, e);
                            }
                        }
                    });
                    if (workFlowListener != null) {
                        workFlowListener.moduleRunning(runningModule);
                    }
                    runningModule.run();
                    while (runningModule.isRunning()) {
                        //没什么用的代码，只是等待执行结束
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    //运行结束后，检测运行是否失败
                    if (runningModule.isRunFailed()) {
                        running = false;
                        runningModule = null;
                        if (workFlowListener != null) {
                            workFlowListener.workFlowException(new Exception("工作流运行失败"));
                        }
                        return;
                    }
                }
            }
            //顺利执行到此，表示所有模块顺利执行完毕
            if (workFlowListener != null) {
                workFlowListener.workFlowCompleted(harvestResults());
            }
            runningModule = null;
        }).start();
    }

    /**
     * 停止工作流
     */
    public void stop() {
        running = false;
        if (runningModule != null && runningModule.isRunning()) {
            runningModule.stop();
            runningModule = null;
        }
    }

    //从输出模块中获取结果，并以最近批次的前缀作为键名
    private Map<String, List<String>> harvestResults() {
        Map<String, List<String>> resultMap = new HashMap<>();
        for (List<WorkModule> modules : moduleList) {
            for (WorkModule module : modules) {
                if (module instanceof OutputModule outputModule) {
                    List<String> resultList = new ArrayList<>();
                    List<Parameter> outputList = outputModule.getOutputedParameterList();
                    for (Parameter parameter : outputList) {
                        resultList.add(parameter.getValue());
                    }
                    resultMap.put(batchPrefixList.getLast(), resultList);
                    return resultMap;
                }
            }
        }
        //如果执行到此，表示没找到输出模块，则返回一个空值
        resultMap.put(batchPrefixList.getLast(), new ArrayList<>());
        return resultMap;
    }

    /**
     * 是否正在运行
     *
     * @return boolean
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 添加工作流完成事件监听器
     *
     * @param listener {@link WorkListener}
     */
    public void addWorkFlowListener(WorkFlowListener listener) {
        this.workFlowListener = listener;
    }

    //根据输入头来设置各个批次的前缀，避免批量化处理时命名重复的问题
    private void setBatchPrefix(InputHeaderModule headerModule) {
        List<Parameter> outputList = headerModule.getOutputedParameterList();
        StringBuilder builder = new StringBuilder();
        for (Parameter parameter : outputList) {
            String value = FilenameUtils
                    .getBaseName(parameter.getValue())
                    .replace("_", ".");
            if (value.contains(".")) {
                value = value.substring(0, value.indexOf("."));
            }
            builder.append(".");
            builder.append(value);
        }
        String prefix = builder.toString();
        if (prefix.startsWith(".")) {
            prefix = prefix.substring(1);
        }
        if (prefixMap.containsKey(prefix)) {
            prefixMap.replace(prefix, prefixMap.get(prefix) + 1);
            prefix = prefix + "(" + prefixMap.get(prefix) + ")";
        } else {
            prefixMap.put(prefix, 0);
        }
        batchPrefixList.add(prefix);
    }
}
