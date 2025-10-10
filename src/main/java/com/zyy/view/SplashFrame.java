package com.zyy.view;

import com.zyy.flow.Dependency;
import com.zyy.flow.ModuleCollection;
import com.zyy.utils.Application;
import com.zyy.view.renderer.Theme;
import com.zyy.view.renderer.ZyyBioTheme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 程序的初始化界面，用于初始化相关数据、资源、字体等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/6
 */
public class SplashFrame extends JFrame {

    private JLabel promptLabel;
    private Timer timer;

    /**
     * 私有构造方法，只允许在本类中的main方法中调用
     */
    private SplashFrame() {
        initGlobalFont();
        initFrame();
        initUI();

        this.setVisible(false);
    }

    //初始化全局字体
    private void initGlobalFont() {
        Font font = new Font(Application.GLOBAL_FONT_NAME, Font.PLAIN, 12);
        FontUIResource fontRes = new FontUIResource(font);
        for (Enumeration<Object> keys = UIManager.getDefaults().keys(); keys.hasMoreElements();) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, fontRes);
            }
        }
    }

    //初始化窗口
    private void initFrame() {
        this.setSize(400, 300);
        this.setUndecorated(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setTitle(Application.getString("mainFrame.title"));
    }

    //初始化界面
    private void initUI() {
        JPanel panel = getPanel();

        JLabel titleLabel = new JLabel(
                Application.getString("splashFrame.titleLabel"), SwingConstants.CENTER);
        Font oldFont = titleLabel.getFont();
        titleLabel.setFont(new Font(oldFont.getName(), oldFont.getStyle(), 24));
        panel.add(titleLabel, BorderLayout.CENTER);

        promptLabel = new JLabel(
                Application.getString("splashFrame.promptLabel.start"));
        promptLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.add(promptLabel, BorderLayout.SOUTH);

        this.getContentPane().setLayout(new BorderLayout());
        this.getContentPane().add(panel);

        timer = new Timer(30, (_) -> panel.repaint());
        timer.start();
    }

    //获取内容面板，该面板重写了绘制方法
    private JPanel getPanel() {
        JPanel panel = new JPanel() {
            private final Random random = new Random();
            private final Color[] color = new Color[]{
                    Color.black, Color.red, Color.white, Color.blue,
                    Color.yellow, Color.cyan, Color.darkGray, Color.green,
                    Color.magenta, Color.orange, Color.pink};
            private int i = 0;
            private boolean reverse = false;

            @Override
            public void paintComponent(Graphics g) {
                g.setColor(Theme.viewBackground);
                g.fillRect(0, 0, getWidth(), getHeight());
                //以中心为原点，随意画各种颜色的各种半径的圆
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int rectCount = 50;
                int rulerX = centerX / rectCount;
                int rulerY = centerY / rectCount;
                g.setColor(color[random.nextInt(color.length)]);
                g.drawRect(rulerX * i, rulerY * i,
                        (centerX - i * rulerX) * 2, (centerY - i * rulerY) * 2);
                if (reverse) {
                    i--;
                } else {
                    i++;
                }
                if (i > rectCount) {
                    reverse = true;
                } else if (i < 0){
                    reverse = false;
                }
            }
        };
        panel.setLayout(new BorderLayout());
        panel.setBorder(new LineBorder(Theme.viewForeground, 1));
        return panel;
    }

    /**
     * 开始加载资源
     */
    public void loading() {
        //逐步加载资源
        new Thread(){
            @Override
            public void run() {
                Application.initSystemComponent();
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                SwingUtilities.invokeLater(()->{
                    promptLabel.setText(Application.getString("splashFrame.promptLabel.loadModules"));
                });
                //初始化系统界面组件相关设置
                Application.initSystemComponent();

                //加载所有的模块信息，包括系统自带的和用户自定义的
                ModuleCollection.loadAllModules();
                //加载所有的工作流信息，包括系统自带的和用户自定义的
                ModuleCollection.loadAllWorkflowTemplates();

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                SwingUtilities.invokeLater(()->{
                    promptLabel.setText(Application.getString("splashFrame.promptLabel.checkDependency"));
                });
                //检查依赖信息
                try {
                    Map<String, List<Dependency>> lackDependencies = Application.checkDependencies();
                    boolean failed = false;
                    for (String key : lackDependencies.keySet()) {
                        if (!lackDependencies.get(key).isEmpty()) {
                            failed = true;
                            break;
                        }
                    }
                    if (failed) {
                        //表示缺少相关依赖信息或者版本信息不一致等
                        DependencyPromptDialog.showDialog(SplashFrame.this, lackDependencies);
                    }
                } catch (Exception e) {
                    //检查依赖时发生异常，则退出程序
                    SwingUtilities.invokeLater(()->{
                        JOptionPane.showMessageDialog(SplashFrame.this, e.getMessage());
                        timer.stop();
                        dispose();
                        System.exit(-1);
                    });
                    return;
                }

                //加载完成后
                SwingUtilities.invokeLater(()->{
                    promptLabel.setText(Application.getString("splashFrame.promptLabel.completed"));
                });
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                SwingUtilities.invokeLater(()->{
                    //加载完成后，停止动画，销毁窗口
                    timer.stop();
                    dispose();
                    //然后跳到主界面
                    changeMainFrame();
                });
            }
        }.start();
    }

    //初始化主界面
    private void changeMainFrame() {
        MainFrame frame = new MainFrame();
        frame.setSize(frame.getWidth() + 20, frame.getHeight());
        //将窗口调整为最大窗口
//        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * 程序入口
     * @param args {@link String}[]
     */
    public static void main(String[] args) {
        //配置界面主题
//        FlatLightLaf.setup();
        ZyyBioTheme.setup();
        ZyyBioTheme.installLafInfo();
        //初始化系统文件配置等
        boolean result = Application.initSystemConfig();
        //启动程序界面
        SplashFrame frame = new SplashFrame();
        if (!result) {
            JOptionPane.showMessageDialog(frame, "程序文件被破坏，请重新安装！\nThe program file has been damaged, please reinstall!");
            System.exit(-1);
        }
        frame.setVisible(true);
        frame.loading();
    }
}
