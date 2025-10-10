package com.zyy.flow;

import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;

import java.io.File;
import java.io.IOException;

/**
 * 输出模块，用于指定输出哪些文件
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/9 8:26
 */
public class OutputModule extends WorkModule{

    //输出头的标签，该标签与SystemModules.xml文件中输出头的名称需要一致
    public static final String tag = "Outputs";
    
    /**
     * 构造方法，创建此类实例对象
     *
     * @param moduleInfo {@link ModuleInfo}
     */
    public OutputModule(ModuleInfo moduleInfo) {
        super(moduleInfo);
    }

    @Override
    protected void initParameters() {
        this.outputedParameterList.clear();
    }

    @Override
    public boolean setOutputDirAndPrefix(String outputDir, String prefix) {
        //输出头模块不需要设置输出目录和前缀
        return true;
    }

    @Override
    public void resetOutputDirAndPrefix(){
        //输出头不需要重置输出信息
    }

    @Override
    public int setInput(String input, int index, boolean extentName){
        if (index >= inputedParameterList.size()) {
            inputedParameterList.add(new Parameter());
            index = inputedParameterList.size()-1;
        }
        super.setInput(input, index, extentName);
        //同时给输出列表也设置为相同的信息,输出和输入都是同一个对象，当修改了输入后，输出即同步修改
        Parameter parameter = inputedParameterList.get(index);
        if (!outputedParameterList.contains(parameter)) {
            outputedParameterList.add(parameter);
        }
        return index;
    }

    @Override
    public void setAllParameters() {
        //输出头同样不需要设置参数
    }

    /**
     * 运行可执行程序
     */
    public void run() {
        running = true;
        //只需要将指定的文件输出即可
        if (this.outputedParameterList.isEmpty()) {
            if (workListener != null) {
                workListener.workException(this, new IOException("No files to output"));
            }
        } else {
            boolean legal = true;
            for (Parameter parameter : this.outputedParameterList) {
                String filePath = parameter.getValue();
                if (!FileUtils.existFile(filePath)) {
                    if (workListener != null) {
                        workListener.workException(this, new IOException(filePath + " - the file does not exist!"));
                    }
                    legal = false;
                }
            }
            if (legal) {
                //如果所有参数设置都正确，则此模块运行正常
                if (workListener != null) {
                    workListener.workComplement(this);
                }
            }
        }
        running = false;
    }
}
