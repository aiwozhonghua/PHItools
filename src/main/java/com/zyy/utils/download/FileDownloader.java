package com.zyy.utils.download;

import com.zyy.utils.StringUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 单个文件的下载器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 14:02
 */
public class FileDownloader {
    //下载线程数量
    private final int THREAD_COUNT = 3;

    private final FilePoint filePoint;
    private long fileLength;

    private boolean isDownloading;//是否正在下载
    private boolean pause; //是否暂定下载
    private boolean cancel; //是否取消下载
    private int childCancelCount;//子线程取消数量
    private int childPauseCount;
    private int childFinishCount;//子线程完成数量
    private int childFailedCount;//子线程失败的数量
    private final HttpUtils httpUtils;
    private long[] threadProgress;//各个子线程下载进度集合
    private File[] cacheFiles; //各个子线程下载缓存数据文件
    private File tempFile; //临时占位文件

    private DownloadListener listener;

    /**
     * 构造方法，创建此类实例对象
     *
     * @param filePoint {@link FilePoint}
     */
    public FileDownloader(FilePoint filePoint) {
        this.filePoint = filePoint;
        this.threadProgress = new long[THREAD_COUNT];
        this.cacheFiles = new File[THREAD_COUNT];
        this.httpUtils = HttpUtils.getInstance();

        resetStatus();
    }

    /**
     * 开始下载
     */
    public void start() {
        if (isDownloading) {
            return;
        }
        resetStatus();
        isDownloading = true;

        //首先获取文件长度
        httpUtils.requestUrl(filePoint.getUrl(), new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                childFailedCount = THREAD_COUNT;
                System.out.println("获取文件长度时出错：" + filePoint.getFileName() + "   -> " + e.getLocalizedMessage());
                updateStatus(e.getLocalizedMessage());
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) {
                if (response.code() != 200 || response.body() == null) {
                    //如果返回码不是正常的200
                    close(response.body());
                    childFailedCount = THREAD_COUNT;
                    System.out.println("获取文件长度时有响应，但仍出错：" + filePoint.getFileName() + "   -> " + response.message());
                    updateStatus(String.valueOf(response.code()));
                    return;
                }
                fileLength = response.body().contentLength();
                if (listener != null) {
                    DownloadEvent event = getEvent(DownloadEvent.FILE_LENGTH, fileLength, 0);
                    listener.changeStatus(event);
                }
                close(response.body());
                //在本地创建一个与资源同样大小的文件来占位
                tempFile = new File(filePoint.getFilePath(), filePoint.getFileName() + ".downloading");
                try (RandomAccessFile tempAccessFile = new RandomAccessFile(tempFile, "rw")) {
                    tempAccessFile.setLength(fileLength);
                } catch (IOException e) {
                    childFailedCount = THREAD_COUNT;
                    System.out.println("设置占位文件时出错：" + filePoint.getFileName() + "   -> " + response.message());
                    updateStatus(e.getLocalizedMessage());
                    response.close();
                    return;
                }
                //将下载任务分配给每个线程
                long blockSize = fileLength / THREAD_COUNT;
                //为每个线程配置并分配任务
                for (int threadId = 0; threadId < THREAD_COUNT; threadId++) {
                    long startIndex = threadId * blockSize;
                    long endIndex = startIndex + blockSize - 1;
                    if (threadId == (THREAD_COUNT - 1)) {
                        //如果是最后一个线程，则下载剩余部分的数据
                        endIndex = fileLength - 1;
                    }
                    downloadByThread(startIndex, endIndex, threadId);
                }
            }
        });
    }

    /**
     * 启动线程开始下载
     *
     * @param startIndex long 下载的起始位置
     * @param endIndex   long 下载的结束位置
     * @param threadId   int 线程id
     */
    private void downloadByThread(long startIndex, long endIndex, int threadId) {
        //根据起始和结束位置，分段下载文件保存到本地
        final long finalStartIndex = allocationRange(startIndex, endIndex, threadId);
        if (finalStartIndex == -1) {
            return;
        }
        httpUtils.downloadFileByRange(filePoint.getUrl(), finalStartIndex, endIndex, new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                childFailedCount++;
                System.out.println("分段下载文件时出错：" + filePoint.getFileName() + "   -> " + e.getLocalizedMessage());
                updateStatus(e.getLocalizedMessage());
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) {
                if (response.code() != 206 || response.body() == null) {
                    //206,表示部分资源成功码，服务器支持断点续传
                    close(response.body());
                    response.close();
                    call.cancel();
                    childFailedCount++;
                    System.out.println("分段下载文件时有响应，但返回码有问题：" + filePoint.getFileName() + "   -> " + response.message());
                    updateStatus(String.valueOf(response.code()));
                    return;
                }
                InputStream is = null;
                RandomAccessFile tempAccessFile = null;
                RandomAccessFile cacheAccessFile = null;
                try {
                    is = response.body().byteStream();
                    //获取前面已经创建的文件
                    tempAccessFile = new RandomAccessFile(tempFile, "rw");
                    cacheAccessFile = new RandomAccessFile(cacheFiles[threadId], "rw");
                    //指定文件开始写入的位置
                    tempAccessFile.seek(finalStartIndex);
                    //将网络流中的数据写入到本地
                    byte[] buffer = new byte[1024 << 2];
                    int length;
                    int total = 0;
                    long progress;
                    while ((length = is.read(buffer)) > 0) {
                        //开始读取数据
                        if (cancel) {
                            //取消，表示该下载任务被取消，相关文件都删除
                            childCancelCount++;
                            updateStatus(null);
                            return;
                        } else if (pause) {
                            //如果暂停，表示断开这次下载的连接
                            childPauseCount++;
                            updateStatus(null);
                            return;
                        }
                        tempAccessFile.write(buffer, 0, length);
                        total += length;
                        progress = finalStartIndex + total;
                        //将该线程最新完成的下载位置记录并保存到缓存文件中
                        cacheAccessFile.seek(0);
                        cacheAccessFile.write((progress + "").getBytes(StandardCharsets.UTF_8));
                        threadProgress[threadId] = progress - startIndex;
                        //更新下载进度
                        updateProgress();
                    }
                    //顺利执行完，表示成功下载
                    close(cacheAccessFile, is, response.body(), tempAccessFile);
                    childFinishCount++;
                    updateStatus(null);
                } catch (Exception e) {
                    childFailedCount++;
                    System.out.println("分段下载文件时响应成功，但仍出错：" + filePoint.getFileName() + "   -> " + e.getLocalizedMessage());
                    updateStatus(e.getLocalizedMessage());
                } finally {
                    close(cacheAccessFile, is, response.body(), tempAccessFile);
                    response.close();
                }
            }
        });
    }

    /**
     * 根据指定的起始和终止位置，结合实际下载的位置，确定最终要起始的位置，如果失败，则返回-1
     * @param startIndex long
     * @param endIndex long
     * @return long
     */
    private long allocationRange(long startIndex, long endIndex, int threadId) {
        long newStartIndex = startIndex;
        File cacheFile = new File(
                filePoint.getFilePath(), filePoint.getFileName() + "_" + threadId + ".cache");
        cacheFiles[threadId] = cacheFile;

        RandomAccessFile cacheAccessFile = null;
        try {
            cacheAccessFile = new RandomAccessFile(cacheFile, "rwd");
            if (cacheFile.exists()) {
                //如果文件存在
                String startIndexStr = cacheAccessFile.readLine();
                if (!StringUtils.isEmpty(startIndexStr)) {
                    newStartIndex = Integer.parseInt(startIndexStr);
                }
            }
        } catch (Exception e) {
            childFailedCount++;
            System.out.println("分配分段下载文件时出错：" + filePoint.getFileName() + "   -> " + e.getLocalizedMessage());
            updateStatus(e.getLocalizedMessage());
            return -1;
        } finally {
            close(cacheAccessFile);
        }
        threadProgress[threadId] = newStartIndex - startIndex;
        if (newStartIndex >= endIndex) {
            //如果记录的最终开始位置跟终止位置，表示已经下载完成
            childFinishCount++;
            return -1;
        }
        return newStartIndex;
    }

    /**
     * 更新当前下载的状态，由于有多个线程在同时下载，
     * 所以要判断所有线程都完成或者都出问题时才触发事件，否则就等正常下载的线程继续下载
     */
    public synchronized void updateStatus(String message) {
        int type = -1;
        if (cancel && (childCancelCount + childFailedCount + childFinishCount) >= THREAD_COUNT) {
            //如果是取消，并且当前取消的数量和失败的数量和结束的数量相加超过线程数量，表示可以触发取消，否则就有线程还在运行
            //清理所有缓存文件和临时文件
            cleanFile(cacheFiles);
            cleanFile(tempFile);
            type = DownloadEvent.CANCEL;
        } else if (pause && ((childPauseCount + childFailedCount + childFinishCount) >= THREAD_COUNT)) {
            //如果是暂停
            type = DownloadEvent.PAUSE;
        } else if (childFailedCount > 0 && (childFailedCount + childFinishCount >= THREAD_COUNT)) {
            //如果有失败线程，并且失败线程和完成线程数量等于总线程数，表示此次下载结束，但下载失败
            type = DownloadEvent.FAILURE;
        } else if (childFinishCount >= THREAD_COUNT) {
            //如果完成的线程数量等于总线程数量，表示下载成功完成
            // 将临时文件清理掉
            cleanFile(cacheFiles);
            //将占位文件重命名为正式名称
            System.out.println("准备重命名文件：" + tempFile.getPath() + "---->" + new File(filePoint.getFilePath(), filePoint.getFileName()).getPath());
            boolean result = tempFile.renameTo(new File(filePoint.getFilePath(), filePoint.getFileName()));
            System.out.println("重命名结果：" + result);
            if (result) {
                type = DownloadEvent.COMPLETED;
            } else {
                type = DownloadEvent.FAILURE;
            }
        }
        if (type != -1) {
            resetStatus();
            if (listener != null) {
                DownloadEvent event = getEvent(type, 0, 0);
                event.setMessage(message);
                listener.changeStatus(event);
            }
        }
    }

    /**
     * 更新下载进度
     */
    private synchronized void updateProgress() {
        if (listener != null) {
            long progress = 0;
            for (long childProgress : threadProgress) {
                progress += childProgress;
            }
            DownloadEvent event = getEvent(DownloadEvent.PROGRESS, fileLength, progress);
            listener.progress(event);
        }
    }

    /**
     * 根据指定的类型创建一个下载事件对象
     *
     * @param type int
     * @return DownloadEvent {@link DownloadEvent}
     */
    private DownloadEvent getEvent(int type, long total, long progress) {
        return new DownloadEvent(filePoint.getUrl(),
                filePoint.getFileName(),
                filePoint.getFilePath(),
                type, total, progress);
    }

    /**
     * 删除临时文件
     *
     * @param files {@link File}
     */
    private void cleanFile(File... files) {
        for (File file : files) {
            if (file != null) {
                try {
                    FileUtils.forceDelete(file);
                } catch (IOException e) {
                    System.err.println("删除文件失败：" + e.getLocalizedMessage());
                }
            }
        }
    }

    /**
     * 重置下载状态
     */
    private void resetStatus() {
        pause = false;
        cancel = false;
        isDownloading = false;
        childCancelCount = 0;
        childFinishCount = 0;
        childPauseCount = 0;
        childFailedCount = 0;

        this.threadProgress = new long[THREAD_COUNT];
        this.cacheFiles = new File[THREAD_COUNT];
        tempFile = null;

    }

    /**
     * 关闭资源
     *
     * @param closes {@link Closeable}
     */
    private void close(Closeable... closes) {
        try {
            for (Closeable closeable : closes) {
                if (closeable != null) {
                    closeable.close();
                }
            }
        } catch (IOException e) {
            //打印日志
            Logger.getGlobal().log(Level.WARNING, e.getLocalizedMessage());
        }
    }

    /**
     * 暂停
     */
    public void pause() {
        pause = true;
    }

    /**
     * 取消
     */
    public void cancel() {
        cancel = true;
    }

    /**
     * 获取下载状态，如果正在下载，返回true
     *
     * @return boolean
     */
    public boolean isDownloading() {
        return isDownloading;
    }

    /**
     * 添加下载事件监听器
     *
     * @param listener {@link DownloadListener}
     */
    public void addDownloadListener(DownloadListener listener) {
        this.listener = listener;
    }

    /*
    //后续还应该加上要断点下载的文件是否发生变化的判断，如果没变，则可以继续下载，否则应该重新下载
复用HTTP协议请求头的ETag字段（属于HTTP 1.1属性），服务端提取文件的指纹（一般为资源实体的哈希值）
server端： 计算出文件的指纹（例如：0cc25a818bfbc3de3f02cc98c），赋值给ETag字段
    client端：
    第一次请求时读取etag值并缓存：
    String etag = httpURLConnection.getHeaderField("ETag");
    ETag: "0cc25a818bfbc3de3f02cc98c"
    第二次请求通过If-None-Match传递etag值到服务端（断点续传时）：
    httpURLConnection.setRequestProperty(“If-None-Match”, "0cc25a818bfbc3de3f02cc98c");
    If-None-Match: "0cc25a818bfbc3de3f02cc98c"
服务器会比对这个客服端发送过来的Etag是否与服务器的相同：
如果相同，就将If-None-Match的值设为false，返回状态为304，客户端继续使用本地缓存，不解析服务器返回的数据；
如果不相同，就将If-None-Match的值设为true，返回状态为200，客户端重新解析服务器返回的数据。
     */
}
