package com.zyy.view.download;

import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.utils.download.DownloadEvent;
import com.zyy.utils.download.DownloadManager;
import com.zyy.view.renderer.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 封装了一个包资源视图的面板，包括名称，大小，提示信息，下载进度，重新下载等信息
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/31 15:59
 */
public class PackagePanel extends JPanel implements ActionListener {

    private final JLabel nameLabel;
    private final JButton downloadButton;
    private final JProgressBar progressBar;

    private final DownloadManager downloadManager;
    private final String url;

    /**
     * 构造方法，创建此类实例对象
     */
    public PackagePanel(String url, DownloadManager downloadManager){
        this.downloadManager = downloadManager;
        this.url = url;

        this.setLayout(new BorderLayout(3,3));

        nameLabel = new JLabel();
        downloadButton = new JButton(UIManager.getIcon("TitlePane.small.restoreIcon"));
        downloadButton.setActionCommand("download");
        progressBar = new JProgressBar(SwingConstants.HORIZONTAL);
        progressBar.setMinimum(0);
        progressBar.setMaximum(100);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        nameLabel.setFont(new Font(Application.GLOBAL_FONT_NAME, Font.PLAIN, 12));
        nameLabel.setText("--");
        downloadButton.addActionListener(this);
        progressBar.setIndeterminate(false);

        this.add(nameLabel, BorderLayout.CENTER);
        this.add(downloadButton, BorderLayout.EAST);
        this.add(progressBar, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("download")) {
            if (downloadManager.isDownloading(this.url)) {
                JOptionPane.showMessageDialog(null, this.url + "-正在下载中");
            } else {
                downloadManager.download(this.url);
            }
        }
    }

    /**
     * 设置进度值
     * @param progress int
     */
    public void setProgress(int progress){
        this.progressBar.setValue(progress);
    }

    public int getProgress(){
        return this.progressBar.getValue();
    }

    /**
     * 设置名称
     * @param name {@link String}
     */
    public void setPackageName(String name){
        this.nameLabel.setText(name);
    }

    /**
     * 设置包文件的大小
     *
     * @param length long
     */
    public void setFileSize(long length) {
        String size = StringUtils.formatByte(length);
        this.nameLabel.setText(this.nameLabel.getText() + " (" + size + ")");
    }

    /**
     * 设置状态
     * @param status int
     */
    public void setDownloadStatus(int status) {
        switch (status) {
            case DownloadEvent.FAILURE -> {
                nameLabel.setForeground(Theme.errorColor);
                nameLabel.setText(nameLabel.getText() +
                        Application.getString("packagePanel.download.error"));
            }
            case DownloadEvent.COMPLETED -> {
                nameLabel.setForeground(Theme.textColor);
                progressBar.setValue(progressBar.getMaximum());
            }
        }
    }
}
