package com.zyy.view;

import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.Theme;
import com.zyy.view.renderer.ThemeCaret;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import org.biojava.nbio.genome.App;

/**
 * 实时显示控制台输出信息的面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/4
 */
public class ConsolePanel extends JPanel {
    private final JTextPane textPane;

    private final JPopupMenu popupMenu;

    private final PrintStream outStream;
    private final PrintStream errorStream;
    private final ActionMenuItem selectedAllItem;
    private final ActionMenuItem copyItem;
    private final ActionMenuItem clearItem;

    /**
     * 构造方法，创建此类实例对象
     */
    public ConsolePanel() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setCaret(new ThemeCaret(textPane));

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(400, 600));
        scrollPane.setMinimumSize(new Dimension(400, 600));
        this.setLayout(new BorderLayout());
        this.add(scrollPane, BorderLayout.CENTER);

        MenuActionListener actionListener = new MenuActionListener();
        popupMenu = new JPopupMenu();
        selectedAllItem = new ActionMenuItem(
                Application.getString("consolePanel.selectedAll"),
                "全选", actionListener);
        popupMenu.add(selectedAllItem);
        copyItem = new ActionMenuItem(
                Application.getString("consolePanel.copy"),
                "复制", actionListener);
        popupMenu.addSeparator();
        clearItem = new ActionMenuItem(Application.getString("consolePanel.clear"),
                "清除", actionListener);
        popupMenu.add(clearItem);
        popupMenu.add(copyItem);

        //添加鼠标响应事件监听器
        textPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    //如果触发弹出菜单
                    popupMenu.show(textPane, e.getX(), e.getY());
                }
            }
        });
        //添加键盘响应事件监听器
        textPane.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if ((e.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) != 0 && e.getKeyCode() == KeyEvent.VK_C) {
                    //如果按下了Ctrl+C，表示要将选中的文本复制到剪贴板中
                    StringUtils.copySelectedText(textPane.getSelectedText());
                }
            }
        });

        outStream = System.out;
        errorStream = System.err;
        System.setOut(new PrintStream(new ConsoleOutputStream(false)));
        System.setErr(new PrintStream(new ConsoleOutputStream(true)));
    }

    /**
     * 向控制台面板中追加信息，保留之前有的信息
     *
     * @param text  String
     * @param error boolean 是否为错误信息
     */
    public void addInfo(String text, boolean error) {
        SimpleAttributeSet attributeSet = new SimpleAttributeSet();
        if (error) {
            StyleConstants.setForeground(attributeSet, Color.red);
        } else {
            StyleConstants.setForeground(attributeSet, Theme.viewForeground);
        }
        Document document = textPane.getStyledDocument();
        try {
            document.insertString(document.getLength(), text, attributeSet);
        } catch (BadLocationException e) {
            System.err.println(
                    Application.getString("consolePanel.io.error") + e.getMessage());
        }
        //每次插入信息后，将光标定位到末尾
        textPane.getCaret().setDot(textPane.getDocument().getLength());
    }

    /**
     * 销毁面板，主要用于释放输出流等信息
     */
    public void disposePanel() {
        if (outStream != null && errorStream != null) {
            System.setOut(outStream);
            System.setErr(errorStream);
            System.out.println(Application.getString("consolePanel.io.restore"));
        }
    }

    /**
     * 更新界面UI语言文本
     */
    public void updateUILanguage() {

    }

    /**
     * 自定义输出到控制面板的输出流
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/5
     */
    private class ConsoleOutputStream extends OutputStream {
        private final boolean error;

        public ConsoleOutputStream(boolean error) {
            this.error = error;
        }

        @Override
        public void write(int b) {
            ConsolePanel.this.addInfo(String.valueOf(b), error);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            ConsolePanel.this.addInfo(new String(b, off, len), error);
        }

        @Override
        public void write(byte[] b) {
            ConsolePanel.this.addInfo(new String(b), error);
        }
    }

    /**
     * 右键弹出菜单项的事件监听器
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/12/5 9:10
     */
    private class MenuActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case "全选" -> {
                    textPane.setSelectionStart(0);
                    textPane.setSelectionEnd(textPane.getStyledDocument().getLength());
                }
                case "复制" -> {
                    StringUtils.copySelectedText(textPane.getSelectedText());
                }
                case "清除"->{
                    textPane.setText("");
                }
            }
        }
    }
}
