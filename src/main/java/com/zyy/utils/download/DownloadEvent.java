package com.zyy.utils.download;

/**
 * 下载文件时的事件对象
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 16:18
 */
public class DownloadEvent {
    public static final int FAILURE = 0;
    public static final int CANCEL = 1;
    public static final int PAUSE = 2;
    public static final int COMPLETED = 3;
    public static final int PROGRESS = 4;
    public static final int FILE_LENGTH = 5;

    private final String url;
    private final String fileName;
    private final String filePath;
    private final int type;
    private final long total;
    private final long progress;
    private  long fileLength;
    private String message;

    /**
     * 构造方法创建此类实例对象
     * @param url {@link String}
     * @param fileName {@link String}
     * @param filePath {@link String}
     * @param type int
     */
    public DownloadEvent(String url, String fileName, String filePath, int type, long total, long progress) {
        this.url = url;
        this.fileName = fileName;
        this.filePath = filePath;
        this.type = type;
        this.total = total;
        this.progress = progress;
    }

    //============= get and set method==============

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUrl() {
        return url;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getType() {
        return type;
    }

    public long getTotal() {
        return total;
    }

    public long getProgress() {
        return progress;
    }

    public long getFileLength() {
        return fileLength;
    }

    public void setFileLength(long fileLength) {
        this.fileLength = fileLength;
    }
}
