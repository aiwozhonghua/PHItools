package com.zyy.utils.download;

/**
 * 下载事件监听器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 15:32
 */
public interface DownloadListener {
    /**
     * 下载状态发生改变时触发此方法
     * @param event {@link DownloadEvent}
     */
    public void changeStatus(DownloadEvent event);

    /**
     * 下载进度发生变化时触发此方法
     * @param event {@link DownloadEvent}
     */
    public void progress(DownloadEvent event);
}
