package com.zyy.view.genome;

import com.zyy.base.Gene;
import com.zyy.base.SequenceTools;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.ActionMenuItem;
import com.zyy.view.renderer.Theme;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用于展示基因信息的表格面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/4
 */
public class GeneTablePanel extends JPanel {
    public final JTable table;
    private final JScrollPane scrollPane;
    private final JPopupMenu popupMenu;
    private final JLabel emptyPromptLabel;
    private final JLabel geneInfoLabel;
    private final ActionMenuItem copyGeneInfoItem;
    private final ActionMenuItem copyDNAItem;
    private final ActionMenuItem copyRNAItem;
    private final ActionMenuItem copyProteinItem;
    private final ActionMenuItem copyProductItem;

    private List<Gene> geneList = new ArrayList<>();

    private GeneSelectedListener geneSelectedListener = null;
    private int[] counts;

    /**
     * 构造方法，创建此类实例对象
     */
    public GeneTablePanel() {
        table = new JTable();
        String[] colNames = new String[Gene.GeneInfoItems.length];
        for (int i = 0; i < colNames.length; i++) {
            colNames[i] = Application.getString(Gene.GeneInfoItems[i]);
        }
        DefaultTableModel defaultTableModel = new DefaultTableModel(new Object[][]{}, colNames);
        table.setModel(defaultTableModel);
        table.setBorder(new LineBorder(Theme.viewForeground, 1));
        table.setRowHeight(table.getRowHeight() + 10);
        DefaultTableCellRenderer tableCellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setToolTipText(value.toString());
                if (row == table.getSelectedRow()) {
                    //如果是被选中的行
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                } else {
                    setBackground(table.getBackground());
                    setForeground(table.getForeground());
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, tableCellRenderer);
        table.setDragEnabled(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setBorder(new LineBorder(Color.white, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setColumnSelectionAllowed(false);
        table.setEnabled(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(table);
        emptyPromptLabel = new JLabel(Application.getString("geneTablePanel.emptyPrompt"), JLabel.CENTER);
        geneInfoLabel = new JLabel(Application.getString("geneTablePanel.geneInfoLabel1") + 0);

        this.setLayout(new BorderLayout());
        showGeneTable(false);

        MenuActionListener menuActionListener = new MenuActionListener();
        popupMenu = new JPopupMenu();
        copyGeneInfoItem = new ActionMenuItem(
                Application.getString("geneTablePanel.copyGeneInfo"),
                "复制基因信息", menuActionListener);
        popupMenu.add(copyGeneInfoItem);
        popupMenu.addSeparator();
        copyDNAItem = new ActionMenuItem(
                Application.getString("geneTablePanel.copyDNA"),
                "复制DNA序列", menuActionListener);
        popupMenu.add(copyDNAItem);
        copyRNAItem = new ActionMenuItem(
                Application.getString("geneTablePanel.copyRNA"),
                "复制RNA序列", menuActionListener);
        popupMenu.add(copyRNAItem);
        copyProteinItem = new ActionMenuItem(
                Application.getString("geneTablePanel.copyProtein"),
                "复制蛋白序列", menuActionListener);
        popupMenu.add(copyProteinItem);
        copyProductItem = new ActionMenuItem(
                Application.getString("geneTablePanel.copyProduct"),
                "复制产物信息", menuActionListener);
        popupMenu.add(copyProductItem);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    //如果按下了左键，则触发基因选中事件
                    int curRow = table.rowAtPoint(e.getPoint());
                    if (curRow == -1) {
                        return;
                    }
                    table.setRowSelectionInterval(curRow, curRow);
                    if (geneSelectedListener != null) {
                        geneSelectedListener.selectedGene(geneList.get(curRow));
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!SwingUtilities.isRightMouseButton(e)) {
                    return;
                }
                int curRow = table.rowAtPoint(e.getPoint());
                if (curRow == -1) {
                    return;
                }
                table.setRowSelectionInterval(curRow, curRow);
                popupMenu.show(table, e.getX(), e.getY());
            }
        });
    }

    /**
     * 设置基因列表数据
     *
     * @param geneList List<Gene>
     */
    public void setGeneData(List<Gene> geneList) {
        this.geneList = geneList;
        DefaultTableModel model = (DefaultTableModel) this.table.getModel();
        //清空当前table中的内容
        model.setRowCount(0);
        if (this.geneList == null || geneList.isEmpty()) {
            showGeneTable(false);
            return;
        }
        showGeneTable(true);

        //new String[]{"序号", "名称", "类型", "正负链", "起始位点", "终止位点", "标签", "GC含量", "产物", "核酸序列", "蛋白序列"};
        for (int i = 0; i < this.geneList.size(); i++) {
            Object[] rowData = getOneGeneInfo(i);
            model.addRow(rowData);
        }
        //设置完之后将滚动条设置为头部
        this.scrollPane.getVerticalScrollBar().setValue(0);
        this.scrollPane.getHorizontalScrollBar().setValue(0);

        counts = getGeneCountInfo();
        this.geneInfoLabel.setText(
                Application.getString("geneTablePanel.geneInfoLabel1") + counts[0] +
                        Application.getString("geneTablePanel.geneInfoLabel2") + counts[1] +
                        Application.getString("geneTablePanel.geneInfoLabel3") + counts[2]);
    }

    /**
     * 注册基因选中事件监听器
     *
     * @param listener GeneSelectedListener
     */
    public void addGeneSelectedListener(GeneSelectedListener listener) {
        this.geneSelectedListener = listener;
    }

    //获取基因数量信息，总数，正链数，负链数
    private int[] getGeneCountInfo() {
        int[] counts = new int[]{0, 0, 0};
        counts[0] = this.geneList.size();
        for (Gene gene : geneList) {
            if (gene.getStrain().equals("+")) {
                counts[1] += 1;
            } else {
                counts[2] += 1;
            }
        }
        return counts;
    }

    //根据索引获取一个基因信息
    private Object[] getOneGeneInfo(int i) {
        Gene gene = this.geneList.get(i);
        return new Object[]{
                i + 1,
                Objects.requireNonNullElse(gene.getName(), ""),
                gene.getType() == null ? "" : gene.getType().getType(),
                Objects.requireNonNullElse(gene.getStrain(), ""),
                gene.getStart(),
                gene.getEnd(),
                Objects.requireNonNullElse(gene.getLocusTag(), ""),
                gene.getGCContent(),
                Objects.requireNonNullElse(gene.getProduct(), ""),
                Objects.requireNonNullElse(gene.getNucleotideSequence(), ""),
                Objects.requireNonNullElse(gene.getProteinSequence(), "")
        };
    }

    //是否展示基因表格
    private void showGeneTable(boolean show) {
        if (show) {
            this.remove(emptyPromptLabel);
            this.add(scrollPane, BorderLayout.CENTER);
            this.add(geneInfoLabel, BorderLayout.SOUTH);
        } else {
            this.remove(scrollPane);
            this.remove(geneInfoLabel);
            this.add(emptyPromptLabel, BorderLayout.CENTER);
        }
    }

    /**
     * 更新界面UI语言文本
     */
    public void updateUILanguage() {
        emptyPromptLabel.setText(Application.getString("geneTablePanel.emptyPrompt"));
        if (counts == null) {
            geneInfoLabel.setText(Application.getString("geneTablePanel.geneInfoLabel1") + 0);
        } else {
            geneInfoLabel.setText(
                    Application.getString("geneTablePanel.geneInfoLabel1") + counts[0] +
                            Application.getString("geneTablePanel.geneInfoLabel2") + counts[1] +
                            Application.getString("geneTablePanel.geneInfoLabel3") + counts[2]);
        }
        copyGeneInfoItem.setText(Application.getString("geneTablePanel.copyGeneInfo"));
        copyDNAItem.setText(Application.getString("geneTablePanel.copyDNA"));
        copyRNAItem.setText(Application.getString("geneTablePanel.copyRNA"));
        copyProteinItem.setText(Application.getString("geneTablePanel.copyProtein"));
        copyProductItem.setText(Application.getString("geneTablePanel.copyProduct"));

        //更新表格列名称
        TableColumnModel columnModel = table.getColumnModel();
        for (int i = 0; i < columnModel.getColumnCount(); i++) {
            String colName = Application.getString(Gene.GeneInfoItems[i]);
            columnModel.getColumn(i).setHeaderValue(colName);
        }
    }

    /**
     * 弹出菜单的时间监听器
     *
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/4
     */
    private class MenuActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (geneList.isEmpty()) {
                return;
            }
            Gene gene = geneList.get(table.getSelectedRow());
            String info = null;
            switch (e.getActionCommand()) {
                case "复制基因信息" -> info = gene.toString();
                case "复制DNA序列" -> info = gene.getNucleotideSequence();
                case "复制RNA序列" -> info = SequenceTools.getRNASequence(gene.getNucleotideSequence());
                case "复制蛋白序列" -> info = gene.getProteinSequence();
                case "复制产物信息" -> info = gene.getProduct();
            }
            StringUtils.copySelectedText(info);
        }
    }
}
