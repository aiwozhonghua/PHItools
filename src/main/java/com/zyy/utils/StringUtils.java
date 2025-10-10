package com.zyy.utils;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 字符串操作相关工具类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public class StringUtils {

    private StringUtils() {

    }

    /**
     * 判断一个字符串对象是否为空
     *
     * @param string String
     * @return boolean
     */
    public static boolean isEmpty(String string) {
        return string == null || string.trim().isEmpty();
    }

    /**
     * 判断一个字符串类型的数组是否为空
     * @param strings {@link String}[]
     * @return boolean
     */
    public static boolean isEmpty(String[] strings){
        return strings == null || strings.length == 0;
    }

    /**
     * 将文本复制到剪贴板
     *
     * @param text String
     */
    public static void copySelectedText(String text) {
        if (StringUtils.isEmpty(text)) {
            return;
        }
        Transferable transferable = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(transferable, null);
    }

    /**
     * 获取文件类型
     * @param path String
     * @return String
     */
    public static String getType(String path) {
        String suffixName = FilenameUtils.getExtension(path).toUpperCase();
        if (suffixName.contains("GB") || suffixName.contains("GEN")) {
            return "GBK";
        } else if (suffixName.contains("FA")) {
            return "FASTA";
        } else if (suffixName.contains("PNG") || suffixName.contains("JP")
                || suffixName.contains("TI") || suffixName.contains("SVG")
                || suffixName.contains("BMP")) {
            return "IMG";
        } else if (suffixName.contains("FQ") || suffixName.contains("FASTQ")) {
            return "FQ";
        } else if (suffixName.contains("TAR") || suffixName.contains("GZ")) {
            return "ZIP";
        } else {
            return "OTHER";
        }
    }

    /**
     * 将字节转换为GB、MB等单位
     * @param byteNumber number
     * @return desc
     */
    public static String formatByte(long byteNumber) {
        //换算单位
        double FORMAT = 1024.0;
        double kbNumber = byteNumber / FORMAT;
        if (kbNumber < FORMAT) {
            return new DecimalFormat("#.##KB").format(kbNumber);
        }
        double mbNumber = kbNumber / FORMAT;
        if (mbNumber < FORMAT) {
            return new DecimalFormat("#.##MB").format(mbNumber);
        }
        double gbNumber = mbNumber / FORMAT;
        if (gbNumber < FORMAT) {
            return new DecimalFormat("#.##GB").format(gbNumber);
        }
        double tbNumber = gbNumber / FORMAT;
        return new DecimalFormat("#.##TB").format(tbNumber);
    }

    /**
     * 将字节转换为GB单位的量
     * @param byteNumber number
     * @return desc
     */
    public static float transferByteToGB(long byteNumber) {
        //换算单位
        float FORMAT = 1024.0f;
        return byteNumber / FORMAT / FORMAT / FORMAT;
    }

    /**
     * 返回当前日期的字符串
     * @return {@link String}
     */
    public static String dateString(){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        return dateFormat.format(new Date());
    }

    /**
     * 将指定的数字四舍五入保留指定的位数，并返回为字符串格式
     * @param value float
     * @param digital 保留的小数点位数
     * @return {@link String}
     */
    public static String formatFloat(float value, int digital) {
        BigDecimal decimal = new BigDecimal(value);
        double result = decimal.setScale(digital, RoundingMode.HALF_UP).doubleValue();
        return String.valueOf(result);
    }

    /**
     * 使用指定的分隔符将数组中的字符串连接起来
     * @param strings {@link String}[]
     * @param sep {@link String}
     * @return String {@link String}
     */
    public static String mergeStringArray(String[] strings, String sep){
        if (strings == null || strings.length == 0) {
            return "";
        }
        if (sep == null) {
            sep = "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < strings.length - 1; i++) {
            builder.append(strings[i]);
            builder.append(sep);
        }
        builder.append(strings[strings.length - 1]);
        return builder.toString();
    }
}
