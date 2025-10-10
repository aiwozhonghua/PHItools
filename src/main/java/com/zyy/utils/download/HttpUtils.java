package com.zyy.utils.download;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;

import java.util.concurrent.TimeUnit;

/**
 * 封装了OkHttp，用于通过http协议进行数据下载
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/25 13:23
 */
public class HttpUtils {

    private static final HttpUtils instance = new HttpUtils();

    private final OkHttpClient okHttpClient;
    private static final int CONNECTION_TIMEOUT = 60;//链接超时，60秒
    private static final int READ_TIMEOUT = 60; //读超时
    private static final int WRITE_TIMEOUT = 60; //写超时

    /**
     * 构造方法，创建此类实例对象
     */
    private HttpUtils(){
        //构造方法中对okHttp实例进行初始化
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(CONNECTION_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS);
        okHttpClient = builder.build();
    }

    /**
     * 获取此类唯一实例对象
     * @return HttpUtils {@link HttpUtils}
     */
    public static HttpUtils getInstance() {
        return instance;
    }

    /**
     * 异步方式从指定的url中下载指定范围的数据
     * @param url {@link String}
     * @param startIndex long
     * @param endIndex long
     * @param callback {@link Callback}
     */
    public void downloadFileByRange(String url, long startIndex, long endIndex, Callback callback){
        //创建一个请求头，里面要设置请求下载的范围，Range：指示服务器要做片段下载，格式：Range bytes=0-1024或者bytes:0-1024
        String range = "bytes=" + startIndex + "-" + endIndex;
        Request request = new Request.Builder()
                .header("RANGE", range)
                .url(url)
                .build();
        doAsync(request, callback);
    }

    /**
     * 根据指定的url进行连接
     * @param url {@link String}
     * @param callback {@link Callback}
     */
    public void requestUrl(String url, Callback callback){
        Request request = new Request.Builder()
                .url(url)
                .build();
        doAsync(request, callback);
    }

    /**
     * 异步请求
     * @param request {@link Request}
     * @param callback {@link Callback}
     */
    private void doAsync(Request request, Callback callback){
        Call call = okHttpClient.newCall(request);
        call.enqueue(callback);
    }
}
