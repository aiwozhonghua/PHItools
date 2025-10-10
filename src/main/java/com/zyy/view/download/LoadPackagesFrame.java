package com.zyy.view.download;

import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.RunUtils;
import com.zyy.utils.download.DownloadEvent;
import com.zyy.utils.download.DownloadListener;
import com.zyy.utils.download.DownloadManager;
import com.zyy.utils.download.PackagesUtils;
import com.zyy.view.ConsoleFrame;
import com.zyy.view.renderer.ZyyBioTheme;
import org.apache.commons.io.FilenameUtils;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自动加载模块资源包的窗口
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/27 21:17
 */
public class LoadPackagesFrame extends JFrame {

    //网络下载器
    private final DownloadManager downloadManager = DownloadManager.getInstance();

    private int completedCount = 0;

    //是否自动加载，即联网下载，然后解压缩
    private boolean isLoading = false;
    private boolean isInstalling = false;
    private final Map<String, PackagePanel> packagePanelMap = new HashMap<>();

    /**
     * 私有构造方法，创建此类实例对象
     */
    public LoadPackagesFrame() {
        this.setSize(400, 400);
        this.setTitle(Application.getString("loadModuleFrame.title"));
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeFrame();
            }
        });
        this.getContentPane().setLayout(new BorderLayout());
        this.setVisible(true);
    }


    /**
     * 关闭窗口时调用此方法
     */
    private void closeFrame() {
        if (isInstalling) {
            int option = JOptionPane.showConfirmDialog(this,
                    Application.getString("loadModuleFrame.prompt1"));
            if (option == JOptionPane.YES_OPTION) {
                dispose();
            }
        } else if (isLoading) {
            int option = JOptionPane.showConfirmDialog(this,
                    Application.getString("loadModuleFrame.prompt2"));
            if (option == JOptionPane.YES_OPTION) {
                //退出，将网络下载暂停
                downloadManager.pauseAll();
                dispose();
            }
        } else {
            dispose();
        }
    }

    /**
     * 加载资源
     */
    public void loadPackages() {
        //首先从本地查看是否已经下载完成，如果没有下载完成，则继续下载
        List<String> localeUrls = PackagesUtils.getPackageUrlListByLocale();
        List<String> packagesList = PackagesUtils.getPackagesListByLocale();
        if (!packagesList.isEmpty()) {
            addPackagePanels(localeUrls);
            for (String url : localeUrls) {
                setPackagePanelStatus(url, DownloadEvent.COMPLETED);
            }
            //如果下载完成，则提示是否立即安装
            int option = JOptionPane.showOptionDialog(this,
                    Application.getString("loadModuleFrame.install.message"),
                    Application.getString("loadModuleFrame.install.title"),
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{
                            Application.getString("loadModuleFrame.install.option1"),
                            Application.getString("loadModuleFrame.install.option2"),
                            Application.getString("loadModuleFrame.install.option3")},
                    Application.getString("loadModuleFrame.install.option1"));
            if (option == 0) {
                installPackages(packagesList);
            } else if (option == 1) {
                //重新下载
                download(true);
            } else {
                closeFrame();
            }
        } else {
            //如果没有下载完成，则判断完全没下载还是正在下载
            if (localeUrls.isEmpty()) {
                //如果为空，表示还没有列表文件，即需要下载列表文件，然后再进行下载操作
                downloadPackageUrlList();
            } else {
                //如果已经有列表文件，则继续下载
                download(false);
            }
        }
    }

    /**
     *
     */
    private void downloadPackageUrlList() {
        isLoading = true;
        isInstalling = false;
        downloadManager.add(PackagesUtils.packageListURL, Application.systemModulesPath, new DownloadListener() {
            @Override
            public void changeStatus(DownloadEvent event) {
                switch (event.getType()) {
                    case DownloadEvent.FAILURE -> {
                        JOptionPane.showMessageDialog(LoadPackagesFrame.this,
                                Application.getString("loadModuleFrame.load.error"));
                    }
                    case DownloadEvent.COMPLETED -> {
                        SwingUtilities.invokeLater(() -> {
                            //开始下载
                            download(false);
                        });
                    }
                }
                //不管是什么状态，都将拉取资源包的下载器移除
                downloadManager.remove(PackagesUtils.packageListURL);
            }

            @Override
            public void progress(DownloadEvent event) {
                System.out.println(event.getFileName() + "   下载进度：" + ((double) event.getProgress() * 100 / event.getTotal()) + "%");
            }
        });
        downloadManager.download(PackagesUtils.packageListURL);
    }

    /**
     * 根据指示下载资源包列表
     *
     * @param force boolean
     */
    private void download(boolean force) {
        isLoading = true;
        isInstalling = false;
        if (force) {
            //如果是强制下载，则将所有缓存文件和已经下载的文件都删除，然后重新下载
            PackagesUtils.deletePackages();
            downloadPackageUrlList();
        }
        //接着下载
        List<String> packageUrlList = PackagesUtils.getPackageUrlListByLocale();
        List<String> packageFileList = PackagesUtils.getDownedPackages();
        addPackagePanels(packageUrlList);
        completedCount = 0;
        for (String url : packageUrlList) {
            boolean completed = false;
            String filePath = null;
            for (String fileName : packageFileList) {
                String urlFileName = url.substring(url.lastIndexOf("/") + 1);
                System.out.println(fileName + "     -> " + FilenameUtils.getName(fileName));
                if (FilenameUtils.getName(fileName).equals(urlFileName)) {
                    completed = true;
                    filePath = fileName;
                    break;
                }
            }
            if (completed) {
                PackagePanel packagePanel = packagePanelMap.get(url);
                packagePanel.setPackageName(FilenameUtils.getName(filePath));
                packagePanel.setFileSize(new File(filePath).length());
                setPackagePanelStatus(url, DownloadEvent.COMPLETED);
                completedCount++;
            } else {
                downloadManager.add(url, Application.systemModulesPath, new DownloadListener() {
                    @Override
                    public void changeStatus(DownloadEvent event) {
                        switch (event.getType()) {
                            case DownloadEvent.FILE_LENGTH -> SwingUtilities.invokeLater(() -> {
                                PackagePanel packagePanel = packagePanelMap.get(event.getUrl());
                                packagePanel.setPackageName(event.getFileName());
                                packagePanel.setFileSize(event.getTotal());
                            });
                            case DownloadEvent.FAILURE -> setPackagePanelStatus(event.getUrl(), event.getType());
                            case DownloadEvent.COMPLETED -> {
                                completedCount++;
                                setPackagePanelStatus(event.getUrl(), event.getType());
                                if (completedCount >= packageUrlList.size()) {
                                    //完成下载
                                    SwingUtilities.invokeLater(() -> installPackages(PackagesUtils.getPackagesListByLocale()));
                                }
                            }
                        }
                    }

                    @Override
                    public void progress(DownloadEvent event) {
                        int progress = (int) (event.getProgress() * 100 / (double) event.getTotal());
                        PackagePanel packagePanel = packagePanelMap.get(event.getUrl());
                        if (progress != packagePanel.getProgress()) {
                            SwingUtilities.invokeLater(() -> packagePanel.setProgress(progress));
                        }
                    }
                });
                downloadManager.download(url);
            }
        }
    }

    //安装资源包
    private void installPackages(List<String> packagesList) {
        isLoading = false;
        isInstalling = true;
        //添加安装面板，然后开始安装
        JPanel installPanel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(Application.getString("loadModuleFrame.install.label"));
        JProgressBar progressBar = new JProgressBar();
        progressBar.setOrientation(JProgressBar.HORIZONTAL);
        progressBar.setIndeterminate(true);
        installPanel.add(label, BorderLayout.CENTER);
        installPanel.add(progressBar, BorderLayout.SOUTH);
        this.getContentPane().add(installPanel, BorderLayout.SOUTH);
        this.revalidate();
        //比较简单，首先检查是否要将目标文件夹清空
        //然后将所有压缩文件进行解压缩即可
        //打开控制台面板
        ConsoleFrame.showConsole();
        //所有的解压缩或者联网安装操作可能比较费时间，因此另开线程进行操作
        new Thread(() -> {
            boolean result = true;
            for (String filePath : packagesList) {
                if (FilenameUtils.isExtension(filePath, "sh")) {
                    //如果是sh脚本文件，则需要进行执行操作
                    int option = RunUtils.runCmd2(filePath);
                    result = option == 0;
                } else {
                    result = FileUtils.unrar(filePath, Application.systemModulesBinariesPath);
                }
                if (!result) {
                    break;
                }
            }
            boolean finalResult = result;
            SwingUtilities.invokeLater(() -> {
                isLoading = false;
                isInstalling = false;
                JOptionPane.showMessageDialog(LoadPackagesFrame.this,
                        finalResult ? Application.getString("loadModuleFrame.install.success") :
                                Application.getString("loadModuleFrame.install.error"));
                closeFrame();
            });
        }).start();
    }

    //添加面板
    private void addPackagePanels(List<String> urls) {
        this.getContentPane().removeAll();
        this.getContentPane().revalidate();
        JPanel packageListPanel = new JPanel(new GridBagLayout());
        JScrollPane scrollPane = new JScrollPane(packageListPanel);
        int i = 0;
        for (String url : urls) {
            PackagePanel packagePanel = new PackagePanel(url, downloadManager);
            packagePanelMap.put(url, packagePanel);
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = i;
            constraints.weightx = 1;
            constraints.gridwidth = 1;
            constraints.insets = new Insets(5, 5, 5, 5);
            constraints.fill = GridBagConstraints.HORIZONTAL;
            packageListPanel.add(packagePanel, constraints);
            i++;
        }
        this.getContentPane().add(scrollPane, BorderLayout.CENTER);
        this.revalidate();
    }

    //给资源包下载面板设置状态
    private void setPackagePanelStatus(String url, int status) {
        PackagePanel panel = this.packagePanelMap.get(url);
        panel.setDownloadStatus(status);
    }

    public static void main(String[] args) {
        ZyyBioTheme.setup();
        new LoadPackagesFrame().loadPackages();
    }
}
