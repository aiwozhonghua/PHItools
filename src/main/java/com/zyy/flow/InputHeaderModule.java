package com.zyy.flow;

import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteResultHandler;

import java.io.File;
import java.io.IOException;

/**
 * 输入头模块，其同样符合工作模块标准，但比较特殊，因为其没有输入，也不需要执行其他程序，
 * 只需要在运行时将指定的要分析的文件路径传递出去即可
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28
 */
public class InputHeaderModule extends WorkModule {

    //输入头的标签，该标签与SystemModules.xml文件中输入头的名称需要一致
    public static final String tag = "Inputs";

    /**
     * 构造方法，创建此类实例对象
     *
     * @param moduleInfo {@link ModuleInfo}
     */
    public InputHeaderModule(ModuleInfo moduleInfo) {
        super(moduleInfo);
    }

    @Override
    protected void initParameters() {
        this.outputedParameterList.clear();
    }

    /**
     * 清空模块的输入输出等信息，但设置的模块参数不变
     */
    public void clearIOInfo() {

    }

    @Override
    public boolean setOutputDirAndPrefix(String outputDir, String prefix) {
        //输入头模块不需要设置输出目录和前缀
        return true;
    }

    @Override
    public void resetOutputDirAndPrefix() {
        //输入头不需要重置输出信息
    }

    @Override
    public int setInput(String input, int index, boolean extentName) {
        //输入头为最顶级，没有需要来自上层的输入了
        return -1;
    }

    @Override
    public void setAllParameters() {
        //输入头同样不需要设置参数
    }

    /**
     * 运行可执行程序
     */
    public void run() {
        running = true;
        runFailed = false;
        //只需要将指定的待分析文件输出即可
        if (this.outputedParameterList.isEmpty()) {
            if (workListener != null) {
                workListener.workException(this, new IOException("No files to be analyzed!"));
            }
            runFailed = true;
            running = false;
        } else {
            for (Parameter parameter : this.outputedParameterList) {
                String filePath = parameter.getValue();
                if (!FileUtils.existFile(filePath)) {
                    if (workListener != null) {
                        workListener.workException(this, new IOException(filePath + " - The specified file to be analyzed does not exist!"));
                    }
                    runFailed = true;
                    running = false;
                    return;
                }
            }
            //执行到此，表示模块运行正常
            if (workListener != null) {
                workListener.workComplement(this);
            }
            running = false;
        }
    }
}
