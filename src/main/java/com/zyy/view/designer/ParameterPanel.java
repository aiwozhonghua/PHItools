package com.zyy.view.designer;

import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;
import com.zyy.view.renderer.Theme;
import org.jdom2.Element;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


/**
 * 模块设计器面板中的面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 15:06
 */
public abstract class ParameterPanel extends JPanel implements ActionListener {

    protected JTable table;
    protected JButton addButton;
    protected JButton selectedAllButton;
    protected JButton deleteButton;

    /**
     * 构造此类实例对象
     */
    public ParameterPanel() {
        this.setLayout(new BorderLayout());

        addButton = new JButton(Application.getString("paraPanel.add"));
        addButton.setActionCommand("添加参数");
        selectedAllButton = new JButton(Application.getString("paraPanel.selectAll"));
        selectedAllButton.setActionCommand("全部选择");
        deleteButton = new JButton(Application.getString("paraPanel.delete"));
        deleteButton.setActionCommand("删除选中");
        addButton.addActionListener(this);
        selectedAllButton.addActionListener(this);
        deleteButton.addActionListener(this);

        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.add(addButton);
        panel.add(selectedAllButton);
        panel.add(deleteButton);
        this.add(panel, BorderLayout.SOUTH);

        table = new JTable();
        initTable();
        table.setRowHeight(table.getRowHeight() + 5);
        table.setDragEnabled(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        table.setCellSelectionEnabled(true);
        table.setColumnSelectionAllowed(true);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setSelectionBackground(Theme.viewSelectedBackground);
        table.setSelectionForeground(Theme.viewSelectedForeground);
        //当焦点从JTable移到其他地方，当前编辑的数据就会固定，使之不处于编辑状态，从而让其他控件可以访问这些输入，也就是立刻失焦。
        table.putClientProperty("terminateEditOnFocusLost", true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(15);
        this.add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * 初始化表格对象的数据模型，只要是表头列数等
     */
    protected abstract void initTable();

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "添加参数" -> addParameter();
            case "全部选择" -> selectedAllParameter();
            case "删除选中" -> deleteSelectedParameter();
        }
    }

    //删除选中的参数
    private void deleteSelectedParameter() {
        int[] rows = table.getSelectedRows();
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        for (int i = 0; i < rows.length; i++) {
            int index = rows[i];
            tableModel.removeRow(index - i);
        }
        //更新序号
        int rowCount = tableModel.getRowCount();
        for (int i = 0; i < rowCount; i++) {
            tableModel.setValueAt(i + 1, i, 0);
        }
    }

    //全选表格中的参数
    private void selectedAllParameter() {
        if (table.getRowCount() <= 0) {
            return;
        }
        table.setRowSelectionInterval(0, table.getRowCount() - 1);
    }

    /**
     * 添加一个参数项
     */
    protected abstract void addParameter();

    /**
     * 清空参数信息
     */
    public void clearInfos(){
        selectedAllParameter();
        deleteSelectedParameter();
    }

    /**
     * 检查各项参数是否不符合要求
     * @return boolean
     */
    public abstract boolean invalidParameters();

    /**
     * 创建该面板所负责的参数部分的元素
     * @param parentElement 父节点
     */
    public abstract void createParameterElement(Element parentElement);

    /**
     * 根据ModuleInfo对象给面板设置参数信息
     * @param moduleInfo {@link ModuleInfo}
     */
    public abstract void setModuleInfo(ModuleInfo moduleInfo);
}
