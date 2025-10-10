package com.zyy;

import com.zyy.utils.StringUtils;
import com.zyy.utils.download.DownloadEvent;
import com.zyy.utils.download.DownloadListener;
import com.zyy.utils.download.DownloadManager;
import com.zyy.view.renderer.ZyyBioTheme;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.Executor;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.validator.routines.UrlValidator;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.UIManager;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;


public class Test {
    public static void main(String[] args) throws Exception{
        ZyyBioTheme.setup();
        ZyyBioTheme.installLafInfo();
        Enumeration<Object> keys = UIManager.getLookAndFeelDefaults().keys();
        List<Icon> iconList = new ArrayList<>();
        List<String> iconKeyList = new ArrayList<>();

        while (keys.hasMoreElements()) {
            String key = keys.nextElement().toString();
            Icon icon = UIManager.getIcon(key);
            if (icon != null) {
                iconKeyList.add(key);
                iconList.add(icon);
            }
        }

//        JFrame frame = new JFrame();
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        Container container = frame.getContentPane();
//        container.setLayout(new FlowLayout());
//
//        for (int i = 0; i < iconList.size(); i++) {
//            JButton button = new JButton(iconList.get(i));
//            button.setToolTipText(iconKeyList.get(i));
//            System.out.println(iconKeyList.get(i));
//            button.addActionListener(_ -> {
//                StringUtils.copySelectedText(button.getToolTipText());
//            });
//            container.add(button);
//        }
//        frame.pack();
//        frame.setVisible(true);

        String programName = System.getProperty("sun.java.command");
        System.out.println("current running java program: " + programName);

//        String cmd = "python";
//        CommandLine commandLine = new CommandLine(cmd);
//        commandLine.addArgument("--version");
//        Executor executor = new DefaultExecutor();
//        executor.execute(commandLine);

        UrlValidator validator = new UrlValidator(UrlValidator.ALLOW_ALL_SCHEMES);
        System.out.println(validator.isValid(""));

        Map<String, Integer> map = new HashMap<>();
        String name1 = "R1_clean_fq.gz";
        String name2 = "R1_clean"+"_fq.gz";
        map.put(name1, 1);
        if (map.containsKey(name2)) {
            map.replace(name2, map.get(name2) + 1);
        }
        System.out.println(map);

        System.out.println(System.getProperty("user.dir"));

    }
}