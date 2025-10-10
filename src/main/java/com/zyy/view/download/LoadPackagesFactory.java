package com.zyy.view.download;

/**
 * 用于管理加载资源包窗口的工厂类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/27 22:01
 */
public class LoadPackagesFactory {

    private static LoadPackagesFrame frame = null;


    /**
     * 加载资源，即调用窗口
     */
    public static void loadPackages() {
        if (frame == null || !frame.isDisplayable()) {
            //如果窗口为空或者不可用，则重新创建，否则设置窗口获得焦点
            frame = new LoadPackagesFrame();
            frame.loadPackages();
        } else {
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();
        }
    }
}
