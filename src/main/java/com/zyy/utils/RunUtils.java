package com.zyy.utils;

import java.util.Map;
import javax.swing.JFrame;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteResultHandler;
import org.apache.commons.exec.Executor;
import org.apache.commons.exec.PumpStreamHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class RunUtils {

    /**
     * 同步执行一个指定的命令，同时获取输出结果，适合输出量较少的命令，
     * <br/>当该命令运行时间较长或者输出大量信息时，则不适合调用此方法
     *
     * @param cmd {@link String}
     * @return output results {@link String}
     * @throws IOException 当执行出现异常时抛出 {@link IOException}
     */
    public static String runCmd(String cmd, String... args) throws IOException {
        CommandLine cmdLine = new CommandLine(cmd);
        Executor executor = new DefaultExecutor();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
        PumpStreamHandler streamHandler = new PumpStreamHandler(outputStream, errorStream);
        executor.setStreamHandler(streamHandler);

        if (args != null) {
            for (String arg : args) {
                cmdLine.addArgument(arg);
            }
        }
        //同步执行
        executor.execute(cmdLine);
        String out = outputStream.toString(StandardCharsets.UTF_8);
        String error = errorStream.toString(StandardCharsets.UTF_8);
        outputStream.close();
        errorStream.close();
        return out + error;
    }

    /**
     * 同步执行命令，返回执行结果，int类型
     *
     * @param cmd  String
     * @param args String[]
     * @return int
     */
    public static int runCmd2(String cmd, String... args) {
        CommandLine cmdLine = new CommandLine(cmd);
        Executor executor = new DefaultExecutor();
        PumpStreamHandler streamHandler = new PumpStreamHandler(System.out, System.err);
        executor.setStreamHandler(streamHandler);

        if (args != null) {
            for (String arg : args) {
                cmdLine.addArgument(arg);
            }
        }
        //同步执行
        int result = -1;
        try {
            result = executor.execute(cmdLine);
            System.out.println("bash started in background!");
        } catch (IOException _) {
        }
        return result;
    }

    /**
     * 异步执行的方式进行外部程序的调用和执行，避免当前程序阻断，并且将输出重定向到系统输出流<br/>
     * 成功建立外部程序的调用时返回true，否则返回false
     *
     * @param cmd     String
     * @param args    String[]
     * @param handler ExecuteResultHandler
     * @return boolean
     */
    public static boolean runCmd(String cmd, String[] args, ExecuteResultHandler handler) {
        CommandLine cmdLine = new CommandLine(cmd);
        Executor executor = new DefaultExecutor();
        PumpStreamHandler streamHandler = new PumpStreamHandler(System.out, System.err);
        executor.setStreamHandler(streamHandler);

        if (args != null) {
            for (String arg : args) {
                cmdLine.addArgument(arg);
            }
        }
        //异步执行，避免阻塞当前线程
        try {
            executor.execute(cmdLine, handler);
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        String cmdPath = "/home/tomcat/桌面/test.sh";
        int result = runCmd2(cmdPath);
        System.out.println(result);

        ProcessBuilder builder = new ProcessBuilder(cmdPath);
        Map<String, String> envMap = builder.environment();
        for (String key : envMap.keySet()) {
            System.out.println(key + " : " + envMap.get(key));
        }

        JFrame frame = new JFrame();
        frame.setSize(300, 400);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
