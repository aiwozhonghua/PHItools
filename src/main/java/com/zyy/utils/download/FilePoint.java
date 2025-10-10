package com.zyy.utils.download;

/**
 * 待下载的目标文件
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 13:56
 */
public class FilePoint {
    //文件名
    private String fileName;
    //文件url
    private String url;
    //文件在本地的路径
    private String filePath;

    public FilePoint(String url) {
        this.url = url;
    }

    public FilePoint(String filePath, String url) {
        this.url = url;
        this.filePath = filePath;
    }

    public FilePoint(String url, String filePath, String fileName) {
        this.url = url;
        this.filePath = filePath;
        this.fileName = fileName;
    }

    //==================get and set method===============

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
