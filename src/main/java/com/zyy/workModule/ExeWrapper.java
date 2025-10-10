package com.zyy.workModule;

import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.Executor;
import org.apache.commons.exec.PumpStreamHandler;
import org.apache.commons.exec.Watchdog;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * 可执行文件的包装器，这种主要针对脚本型可执行文件，如R、Python脚本等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/20 13:54
 */
public class ExeWrapper {

    private final CommandLine commandLine;
    private final Executor executor;
    private final String scriptName = "/home/tomcat/桌面/bioAnaplatform/modules/binaries/SCFinder/test.sh";
//    private final String scriptName = "Rscript";

    /**
     * 构造方法，创建此类实例对象
     */
    public ExeWrapper(){
        String executePath = scriptName;
        commandLine = new CommandLine(executePath);
        executor = new DefaultExecutor();
        ExecuteWatchdog watchdog = new ExecuteWatchdog(Long.MAX_VALUE);
        PumpStreamHandler handler = new PumpStreamHandler(System.out, System.err);
        executor.setStreamHandler(handler);
        executor.setWatchdog(watchdog);
    }

    //设置参数
    public void setParameters(String[] args){
        commandLine.addArgument("--version");
        if (args == null) {
            return;
        }
        commandLine.addArguments(args);
    }

    /**
     * 同步运行程序，运行可执行程序时，当前进程被阻塞，处于等待状态，直至运行完成
     */
    public void launch(){
        try {
            int exitValue = executor.execute(commandLine);
            System.exit(exitValue);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        ExeWrapper exeWrapper = new ExeWrapper();
        exeWrapper.setParameters(args);
        exeWrapper.launch();
    }
}
