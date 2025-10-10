package com.zyy.view.genome;

import com.zyy.base.SequenceTools;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.ActionMenuItem;
import com.zyy.view.renderer.Theme;
import com.zyy.view.renderer.ThemeCaret;

import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Document;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * 用于展示序列的面板，包括DNA、RNA和蛋白序列
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/1
 */
public class SequencePanel extends JPanel {

    private final JTextPane textPane;
    private final JTextArea longSeqArea;
    private final ActionMenuItem selectAllItem;
    private final ActionMenuItem copyItem;
    private final ActionMenuItem copyHighlightItem;
    private JTextComponent visiblePane;
    private final JLabel sequenceInfoLabel;
    private final JScrollPane scrollPane;

    private final JPopupMenu popupMenu;

    private boolean isNucleotide = true;

    /**
     * 构造方法，创建此类实例对象
     */
    public SequencePanel() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setCaret(new ThemeCaret(textPane));
        Font oldFont = textPane.getFont();
        textPane.setFont(new Font(oldFont.getName(), oldFont.getStyle(), oldFont.getSize() + 2));

        longSeqArea = new JTextArea();
        longSeqArea.setEditable(false);
        longSeqArea.setLineWrap(true);
        longSeqArea.setCaret(new ThemeCaret(longSeqArea));
        longSeqArea.setFont(textPane.getFont());

        scrollPane = new JScrollPane();
        this.setLayout(new BorderLayout());
        this.add(scrollPane, BorderLayout.CENTER);

        sequenceInfoLabel = new JLabel();
        sequenceInfoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        this.add(sequenceInfoLabel, BorderLayout.SOUTH);

        MenuActionListener actionListener = new MenuActionListener();
        popupMenu = new JPopupMenu();
        selectAllItem = new ActionMenuItem(
                Application.getString("sequencePanel.selectAll"),
                "全选", actionListener);
        popupMenu.add(selectAllItem);
        popupMenu.addSeparator();
        copyItem = new ActionMenuItem(
                Application.getString("sequencePanel.copy"),
                "复制", actionListener);
        popupMenu.add(copyItem);
        copyHighlightItem = new ActionMenuItem(
                Application.getString("sequencePanel.copyHighlight"),
                "复制高亮区域", actionListener);
        popupMenu.add(copyHighlightItem);

        //init data
        sequenceInfoLabel.setText(Application.getString("sequencePanel.emptyPrompt"));

        //初始化滚动窗口中显示的文本面板
        visiblePane = textPane;
        scrollPane.setViewportView(visiblePane);
    }

    /**
     * 向序列面板中设置序列，不保留之前有的序列
     *
     * @param sequence     String
     * @param isNucleotide boolean 是否为核酸类型
     */
    public void setSequence(String sequence, boolean isNucleotide) {
        this.isNucleotide = isNucleotide;
        visiblePane.setText("");
        addSequence(sequence, isNucleotide);
        //如果是设置序列，则将滚动条设置到开头
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    /**
     * 向序列面板中追加序列，保留之前有的序列
     *
     * @param sequence     String
     * @param isNucleotide boolean 是否为核酸类型
     */
    public void addSequence(String sequence, boolean isNucleotide) {
        if (StringUtils.isEmpty(sequence)) {
            return;
        }
        int totalLength = visiblePane.getText().length() + sequence.length();
        if (totalLength > 1000) {
            //如果序列过长，则不再用颜色展示
            String allSequence = visiblePane.getText() + sequence;
            changeSequencePane(longSeqArea);
            int chunkSize = 10000; // 分块大小，可以根据需要调整
            for (int i = 0; i < allSequence.length(); i += chunkSize) {
                String chunk = allSequence.substring(i, Math.min(i + chunkSize, allSequence.length()));
                longSeqArea.append(chunk);
            }
        } else {
            sequence = visiblePane.getText() + sequence;
            changeSequencePane(textPane);
            visiblePane.setText("");
            char[] chars = sequence.toUpperCase().toCharArray();
            SimpleAttributeSet attributeSet = new SimpleAttributeSet();
            for (char c : chars) {
                if (isNucleotide) {
                    //如果是核酸类型
                    StyleConstants.setBackground(attributeSet, Theme.nucleotideColorMap.getOrDefault(c, Theme.unknownColor));
                } else {
                    //则是蛋白序列
                    StyleConstants.setBackground(attributeSet, Theme.aminoColorMap.getOrDefault(c, Theme.unknownColor));
                }
                StyleConstants.setForeground(attributeSet, Theme.textColor);
                Document document = textPane.getStyledDocument();
                try {
                    document.insertString(document.getLength(), String.valueOf(c), attributeSet);
                } catch (BadLocationException e) {
                    System.err.println(
                            Application.getString("sequencePanel.error1") + e.getMessage());
                }
            }
        }
        updateSequenceInfo();
    }

    /**
     * 设置选中指定区域内的文本
     *
     * @param start int
     * @param end   int
     */
    public void selectText(int start, int end) {
        this.visiblePane.setSelectionStart(start);
        this.visiblePane.setSelectionEnd(end);
        Highlighter highlighter = this.visiblePane.getHighlighter();
        highlighter.removeAllHighlights();
        try {
            highlighter.addHighlight(start, end,
                    new DefaultHighlighter.DefaultHighlightPainter(Theme.minorBackground));
        } catch (BadLocationException e) {
            System.err.println(Application.getString("sequencePanel.error2"));
        }
    }

    //切换展示序列信息的面板
    private void changeSequencePane(JTextComponent pane) {
        visiblePane = pane;
        scrollPane.setViewportView(visiblePane);
        //添加鼠标响应事件监听器
        visiblePane.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                visiblePane.setFocusable(true);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    //如果触发弹出菜单
                    popupMenu.show(visiblePane, e.getX(), e.getY());
                }
            }
        });
        //添加键盘响应事件监听器
        visiblePane.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if ((e.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) != 0 && e.getKeyCode() == KeyEvent.VK_C) {
                    //如果按下了Ctrl+C，表示要将选中的文本复制到剪贴板中
                    StringUtils.copySelectedText(visiblePane.getSelectedText());
                }
            }
        });

    }

    //每当添加了序列后，就更新信息
    private void updateSequenceInfo() {
        String sequence = visiblePane.getText();
        if (StringUtils.isEmpty(sequence)) {
            sequenceInfoLabel.setText(Application.getString("sequencePanel.emptyPrompt"));
        } else {
            String gcContent = StringUtils.formatFloat(SequenceTools.getGCContent(sequence), 2);
            int length = sequence.length();
            String info = isNucleotide ?
                    Application.getString("sequencePanel.info.prompt1") + length + Application.getString("sequencePanel.info.prompt2") + gcContent :
                    Application.getString("sequencePanel.info.prompt1") + length;
            sequenceInfoLabel.setText(info);
        }
    }

    //复制高亮片段
    private void copyHighlightFragment() {
        Highlighter.Highlight[] highlights = visiblePane.getHighlighter().getHighlights();
        if (highlights == null || highlights.length == 0) {
            return;
        }
        Highlighter.Highlight highlight = highlights[0];
        try {
            int start = highlight.getStartOffset();
            int end = highlight.getEndOffset();
            String highlightText = visiblePane.getText(start, end - start);
            StringUtils.copySelectedText(highlightText);
        } catch (BadLocationException e) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("sequencePanel.error3"));
        }
    }

    /**
     * 更新界面语言文本
     */
    public void updateUILanguage() {
        updateSequenceInfo();
        selectAllItem.setText(Application.getString("sequencePanel.selectAll"));
        copyItem.setText(Application.getString("sequencePanel.copy"));
        copyHighlightItem.setText(Application.getString("sequencePanel.copyHighlight"));
    }

    /**
     * 弹出菜单项的点击事件监听器
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/7
     */
    private class MenuActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case "全选" -> {
                    visiblePane.setSelectionStart(0);
                    visiblePane.setSelectionEnd(visiblePane.getText().length());
                }
                case "复制" -> StringUtils.copySelectedText(visiblePane.getSelectedText());
                case "复制高亮区域" -> copyHighlightFragment();
            }
        }
    }
}
