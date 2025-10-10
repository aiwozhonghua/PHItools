package com.zyy.view.flow;

import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.view.renderer.ParameterTableCellEditor;
import com.zyy.view.renderer.ParameterTableCellRender;
import com.zyy.view.renderer.ParameterTableModel;
import com.zyy.view.renderer.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 用于展示和编辑模块参数的对话框
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/25
 */
public class ModuleParameterDialog extends JDialog implements ActionListener {
    private final List<Parameter> parameterList;

    private final JTable parameterTable;

    /**
     * 构造方法，根据参数创建此类实例对象
     * @param owner {@link Window}
     * @param title {@link String}
     * @param parameterList {@link List<Parameter>}
     */
    public ModuleParameterDialog(Window owner, String title, List<Parameter> parameterList) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.parameterList = parameterList;

        this.setSize(800, 400);
        this.setLocationRelativeTo(owner);

        parameterTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(parameterTable);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        this.getContentPane().setLayout(new BorderLayout());
        this.getContentPane().add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 3));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        JButton okButton = new JButton(Application.getString("moduleParameterDialog.okButton"));
        okButton.setActionCommand("确定更改");
        JButton cancelButton = new JButton(Application.getString("moduleParameterDialog.cancelButton"));
        cancelButton.setActionCommand("取消更改");

        okButton.addActionListener(this);
        cancelButton.addActionListener(this);

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        this.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        initContentPanel();

        fillParameters();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "确定更改" -> {
                boolean result = updateParameters();
                if (!result) {
                    JOptionPane.showMessageDialog(this,
                            Application.getString("moduleParameterDialog.submit.error"));
                }
                dispose();
            }
            case "取消更改" -> this.dispose();
        }
    }

    //更新参数项
    private boolean updateParameters() {
        if (parameterList == null || parameterList.isEmpty()) {
            return true;
        }
        //逐一将各个参数值进行更新
//        new String[]{"序号", "使用", "参数名", "参数值", "说明"}
        TableModel model = parameterTable.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            Parameter parameter = parameterList.get(i);
            boolean used = (boolean) model.getValueAt(i, 1);
            String key = (String) model.getValueAt(i, 2);
            String value = (String) model.getValueAt(i, 3);
            if (key.equals(parameter.getKey())) {
                //再次检查参数的键名是否一致
                parameter.setSelected(used);
                parameter.setValue(value);
            } else {
                return false;
            }
        }
        return true;
    }

    //向表格中填充各项参数
    private void fillParameters() {
        if (parameterList == null || parameterList.isEmpty()) {
            this.getContentPane().add(
                    new JLabel(Application.getString("moduleParameterDialog.fill.error")), BorderLayout.NORTH);
            return;
        }
//        new String[]{"序号", "使用", "参数名", "参数值", "说明"}
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        for (int i = 0; i < parameterList.size(); i++) {
            Parameter parameter = parameterList.get(i);
            Object[] rowData = new Object[]{i + 1, parameter.isSelected(),
                    parameter.getKey(), parameter.getValue(),
                    parameter.getDescription()};
            tableModel.addRow(rowData);
        }
    }

    //初始化内容面板，根据所有的参数列表来进行设置
    private void initContentPanel() {
        String[] titles = new String[]{
                Application.getString("moduleParameterDialog.table.col.id"),
                Application.getString("moduleParameterDialog.table.col.use"),
                Application.getString("moduleParameterDialog.table.col.key"),
                Application.getString("moduleParameterDialog.table.col.value"),
                Application.getString("moduleParameterDialog.table.col.description")
        };
        parameterTable.setModel(new ParameterTableModel(new Object[][]{}, titles));
        parameterTable.setRowHeight(parameterTable.getRowHeight() + 5);
        parameterTable.setDragEnabled(false);
        parameterTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        parameterTable.setShowHorizontalLines(true);
        parameterTable.getTableHeader().setReorderingAllowed(false);
        parameterTable.setCellSelectionEnabled(true);
        parameterTable.setColumnSelectionAllowed(false);
        parameterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        parameterTable.setSelectionBackground(Theme.viewSelectedBackground);
        parameterTable.setSelectionForeground(Theme.viewSelectedForeground);
        //当焦点从JTable移到其他地方，当前编辑的数据就会固定，使之不处于编辑状态，从而让其他控件可以访问这些输入，也就是立刻失焦。
        parameterTable.putClientProperty("terminateEditOnFocusLost", true);

        //设置渲染器
        parameterTable.setDefaultRenderer(Object.class, new ParameterTableCellRender(parameterList));
        TableColumnModel columnModel = parameterTable.getColumnModel();
        columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(new JCheckBox()));
        columnModel.getColumn(3).setCellEditor(new ParameterTableCellEditor(new JComboBox<String>(), parameterList));
    }
}
