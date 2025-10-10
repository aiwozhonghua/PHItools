package com.zyy.utils.download;

import com.zyy.utils.Application;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.validator.routines.UrlValidator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 模块资源包工具类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/28 15:22
 */
public class PackagesUtils {
    //保存了所有资源包的文件的url
    public static final String packageListURL = "https://gitee.com/rgnwj/bio-ana-packages/raw/master/packageList.txt";

    /**
     * 从本地获得已经下载完成的资源包，如果不满足，则返回空列表集合
     * @return List<String>
     */
    public static List<String> getPackagesListByLocale(){
        List<String> packagesList = new ArrayList<>();
        List<String> urls = getPackageUrlListByLocale();
        if (urls.isEmpty()) {
            return packagesList;
        }
        for (String url : urls) {
            String fileName = url.substring(url.lastIndexOf("/") + 1);
            File file = new File(Application.systemModulesPath, fileName);
            if (file.exists()) {
                packagesList.add(file.getPath());
            } else {
                packagesList.clear();
                break;
            }
        }
        return packagesList;
    }

    public static List<String> getDownedPackages(){
        List<String> packagesList = new ArrayList<>();
        List<String> urls = getPackageUrlListByLocale();
        if (urls.isEmpty()) {
            return packagesList;
        }
        for (String url : urls) {
            String fileName = url.substring(url.lastIndexOf("/") + 1);
            File file = new File(Application.systemModulesPath, fileName);
            if (file.exists()) {
                packagesList.add(file.getPath());
            }
        }
        return packagesList;
    }

    /**
     * 从本地获取资源包url列表
     *
     * @return List<String>
     */
    public static List<String> getPackageUrlListByLocale() {
        List<String> urlList = new ArrayList<>();
        File file = new File(Application.systemModulesPath, "packageList.txt");
        if (!file.exists()) {
            return urlList;
        }
        UrlValidator validator = new UrlValidator(UrlValidator.ALLOW_ALL_SCHEMES);
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            List<String> lines = reader.lines().toList();
            for (String line : lines) {
                if (validator.isValid(line.trim())) {
                    //如果该行是有效的url则保存，否则异常
                    urlList.add(line.trim());
                } else {
                    throw new IOException("line error:" + line);
                }
            }
        } catch (IOException e) {
            urlList.clear();
        }
        return urlList;
    }

    /**
     * 将所有下载完成或者缓存文件都删除
     */
    public static void deletePackages(){
        File dir = new File(Application.systemModulesPath);
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            String[] extendNames = new String[]{
                    "rar", "zip", "tar", "gz", "downloading", "txt", "cache"
            };
            if (FilenameUtils.isExtension(file.getName(), extendNames)) {
                file.delete();
            }
        }
    }
}
