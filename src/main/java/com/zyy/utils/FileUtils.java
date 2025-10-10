package com.zyy.utils;

import com.github.junrar.Archive;
import com.github.junrar.exception.RarException;
import com.github.junrar.rarfile.FileHeader;
import org.apache.commons.io.FilenameUtils;
import org.jdom2.Document;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 关于文件操作的工具类
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/13 8:55
 */
public class FileUtils {

    /**
     * 私有构造方法，不允许外部创建此类实例对象
     */
    private FileUtils() {

    }

    /**
     * 判断指定的路径的文件是否存在
     *
     * @param path {@link String}
     * @return boolean
     */
    public static boolean existFile(String path) {
        if (StringUtils.isEmpty(path)) {
            return false;
        }
        boolean exist;
        try {
            exist = new File(path).exists();
        } catch (Exception e) {
            exist = false;
        }
        return exist;
    }

    /**
     * 获取文件大小
     *
     * @param path String
     * @return long
     */
    public static long getFileSize(String path) {
        if (!existFile(path)) {
            return 0;
        }
        return new File(path).length();
    }

    public static String getFileName(String path) {
        return FilenameUtils.getName(path);
    }

    /**
     * 将指定的文件复制到指定的目标文件夹中
     *
     * @param filePaths List<String>
     * @param dir       File
     */
    public static boolean copyFilesToTargetDir(List<String> filePaths, File dir) {
        for (String filePath : filePaths) {
            try {
                org.apache.commons.io.FileUtils.copyFileToDirectory(new File(filePath), dir);
            } catch (IOException e) {
                System.err.println("复制文件：" + filePaths + "到文件夹：" + dir.getPath() + "失败");
                return false;
            }
        }
        return true;
    }

    /**
     * 判断文件是否已经存在于指定的目录中
     *
     * @param file {@link File}
     * @param dir  {@link File}
     * @return boolean
     */
    public static boolean existInTargetDir(File file, File dir) {
        if (file == null || dir == null) {
            return false;
        }
        return existFile(new File(dir, file.getPath()).getPath());
    }

    /**
     * 创建目录，成功返回true，否则返回false
     *
     * @param dir String path
     * @return boolean
     */
    public static boolean createDir(String dir) {
        File file = new File(dir);
        if (file.exists()) {
            try {
                org.apache.commons.io.FileUtils.deleteDirectory(file);
            } catch (IOException e) {
                return false;
            }
        }
        try {
            org.apache.commons.io.FileUtils.forceMkdir(file);
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    /**
     * 将xml文档写入到指定的文件中
     *
     * @param document {@link Document}
     * @param file     {@link File}
     * @return boolean
     */
    public static boolean writeXmlFile(Document document, File file) {
        if (document == null || file == null) {
            return false;
        }
        Format format = Format.getCompactFormat();
        format.setEncoding("UTF-8");
        format.setIndent("    ");
        XMLOutputter xmlOutputter = new XMLOutputter(format);
        try {
            xmlOutputter.output(document, new FileWriter(file));
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    /**
     * 向指定的目录下解压缩rar压缩文件
     *
     * @param rarPath   {@link String}
     * @param outputDir {@link String}
     * @return boolean
     */
    public static boolean unrar(String rarPath, String outputDir) {
        boolean result = true;
        try (Archive archive = new Archive(new File(rarPath))) {
            FileHeader fileHeader = archive.nextFileHeader();
            while (fileHeader != null) {
                if (!fileHeader.isDirectory()) {
                    String outputFilePath = outputDir + File.separator + fileHeader.getFileName().trim();
                    File outputFile = new File(outputFilePath);
                    if (!outputFile.getParentFile().exists()) {
                        outputFile.getParentFile().mkdirs();
                    }
                    OutputStream outputStream = new FileOutputStream(outputFile);
                    archive.extractFile(fileHeader, outputStream);
                    outputStream.close();
                }
                fileHeader = archive.nextFileHeader();
            }
        } catch (RarException | IOException e) {
            e.printStackTrace();
            result = false;
        }
        return result;
    }

    /**
     * 将指定的文件集合合并为一个文件
     *
     * @param files          {@link List<String>}
     * @param targetFilePath {@link String}
     * @return boolean
     */
    public static boolean mergeFiles(List<String> files, String targetFilePath) {
        if (files == null || files.isEmpty()) {
            return false;
        }
        boolean result = true;
        File targetFile = new File(targetFilePath);
        BufferedReader reader = null;
        BufferedWriter writer = null;
        String line;
        try {
            writer = new BufferedWriter(new FileWriter(targetFile));
            for (String file : files) {
                reader = new BufferedReader(new FileReader(file));
                while ((line = reader.readLine()) != null) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            result = false;
        } finally {
            //最后收尾，关闭流，同时如果合并失败，则将目标文件删除
            try {
                if (reader != null) reader.close();
                if (writer != null) writer.close();
                if (!result) targetFile.delete();
            } catch (Exception _) {
            }
        }
        return result;
    }

    /**
     * 批量重命名文件，注意，重命名的文件其后缀名与原文件一致
     *
     * @param files      {@link List<String>}
     * @param folderPath {@link String}
     * @param prefix     {@link String}
     * @return boolean
     */
    public static boolean renameFiles(List<String> files, String folderPath, String prefix) {
        if (files == null || files.isEmpty()) {
            return false;
        }
        if (StringUtils.isEmpty(folderPath) || StringUtils.isEmpty(prefix)) {
            return false;
        }
        boolean result = true;
        List<File> newFileList = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            File oldFile = new File(files.get(i));
            File newFile = new File(folderPath, prefix + (i + 1) + "." + FilenameUtils.getExtension(oldFile.getPath()));
            result = oldFile.renameTo(newFile);
            if (result) {
                newFileList.add(newFile);
            } else {
                break;
            }
        }
        if (!result) {
            //如果不成功，则将已经成功重命名的也都删除
            for (File file : newFileList) {
                file.delete();
            }
        } else {
            newFileList.clear();
        }
        return result;
    }
}
