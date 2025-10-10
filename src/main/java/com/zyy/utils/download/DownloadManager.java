package com.zyy.utils.download;

import java.util.HashMap;
import java.util.Map;

/**
 * 下载管理器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 15:42
 */
public class DownloadManager {
    private static final DownloadManager instance = new DownloadManager();

    //下载目录
    private final String downloadDir = System.getProperty("java.io.tmpdir");
    private final Map<String, FileDownloader> downloadTasks;

    /**
     * 私有构造方法，创建此类实例对象
     */
    private DownloadManager() {
        downloadTasks = new HashMap<>();
    }

    /**
     * 获取此类唯一实例对象
     *
     * @return DownloadManager {@link DownloadManager}
     */
    public static DownloadManager getInstance() {
        return instance;
    }

    /**
     * 下载文件
     *
     * @param urls {@link String}[]
     */
    public void download(String... urls) {
        for (String url : urls) {
            if (downloadTasks.containsKey(url)) {
                downloadTasks.get(url).start();
            }
        }
    }

    /**
     * 从url中获取文件名
     *
     * @param url {@link String}
     * @return fileName {@link String}
     */
    public String getFileName(String url) {
        return url.substring(url.lastIndexOf("/") + 1);
    }

    /**
     * 暂停所有下载任务
     */
    public void pauseAll(){
        pause(downloadTasks.keySet().toArray(new String[0]));
    }

    /**
     * 暂停指定的url的下载任务
     *
     * @param urls {@link String}[]
     */
    public void pause(String... urls) {
        for (String url : urls) {
            if (downloadTasks.containsKey(url)) {
                downloadTasks.get(url).pause();
            }
        }
    }

    /**
     * 取消指定的url的下载任务
     *
     * @param urls {@link String}[]
     */
    public void cancel(String... urls) {
        for (String url : urls) {
            if (downloadTasks.containsKey(url)) {
                downloadTasks.get(url).cancel();
            }
        }
    }

    /**
     * 添加一个要下载的任务
     *
     * @param url      {@link String}
     * @param filePath {@link String}
     * @param listener {@link DownloadListener}
     */
    public void add(String url, String filePath, DownloadListener listener) {
        if (filePath == null) {
            filePath = downloadDir;
        }
        FilePoint filePoint = new FilePoint(url, filePath, getFileName(url));
        FileDownloader downloader = new FileDownloader(filePoint);
        downloader.addDownloadListener(listener);
        downloadTasks.put(url, downloader);
    }

    /**
     * 移除一个指定键值的下载对象
     *
     * @param key String
     */
    public void remove(String key) {
        if (key != null) {
            downloadTasks.remove(key);
        }
    }

    /**
     * 判断指定的url是否还在下载
     *
     * @param url {@link String}
     * @return boolean
     */
    public boolean isDownloading(String url) {
        boolean result = false;
        if (downloadTasks.containsKey(url)) {
            result = downloadTasks.get(url).isDownloading();
        }
        return result;
    }
}
