package com.zyy.utils;

import java.util.Arrays;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

import java.util.Random;
import oshi.util.Util;

/**
 * 系统的内存和CPU使用信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/6
 */
public class SystemMetric {

    public static final Random random = new Random();

    public static GlobalMemory memory;
    public static CentralProcessor cpu;

    public static final float TOTAL_MEMORY;

    static {
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hal = systemInfo.getHardware();
        memory = hal.getMemory();
        cpu = hal.getProcessor();
        TOTAL_MEMORY = StringUtils.transferByteToGB(memory.getTotal());
    }

    /**
     * 获取已使用内存大小，单位Gb
     *
     * @return float
     */
    public static float getUsedMemory() {
        return StringUtils.transferByteToGB(memory.getTotal() - memory.getAvailable());
    }

    /**
     * 获取CPU使用率百分比
     *
     * @return float
     */
    public static float getCPUPercent() {
        long[] prevTicks = cpu.getSystemCpuLoadTicks();
        // Wait a second...
        Util.sleep(1000);
        long[] ticks = cpu.getSystemCpuLoadTicks();
        long user = ticks[CentralProcessor.TickType.USER.getIndex()] - prevTicks[CentralProcessor.TickType.USER.getIndex()];
        long nice = ticks[CentralProcessor.TickType.NICE.getIndex()] - prevTicks[CentralProcessor.TickType.NICE.getIndex()];
        long sys = ticks[CentralProcessor.TickType.SYSTEM.getIndex()] - prevTicks[CentralProcessor.TickType.SYSTEM.getIndex()];
        long idle = ticks[CentralProcessor.TickType.IDLE.getIndex()] - prevTicks[CentralProcessor.TickType.IDLE.getIndex()];
        long ioWait = ticks[CentralProcessor.TickType.IOWAIT.getIndex()] - prevTicks[CentralProcessor.TickType.IOWAIT.getIndex()];
        long irq = ticks[CentralProcessor.TickType.IRQ.getIndex()] - prevTicks[CentralProcessor.TickType.IRQ.getIndex()];
        long softIrq = ticks[CentralProcessor.TickType.SOFTIRQ.getIndex()] - prevTicks[CentralProcessor.TickType.SOFTIRQ.getIndex()];
        long steal = ticks[CentralProcessor.TickType.STEAL.getIndex()] - prevTicks[CentralProcessor.TickType.STEAL.getIndex()];
        long totalCpu = user + nice + sys + idle + ioWait + irq + softIrq + steal;
        return (float) (user * 100) / totalCpu;
    }
}