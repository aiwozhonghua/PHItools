package com.zyy.view.flow;

import com.zyy.flow.InputHeaderModule;
import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.view.module.InputModuleComponent;
import com.zyy.view.renderer.FileChooseTableCellEditor;
import com.zyy.view.renderer.InputHeaderTableModel;
import com.zyy.view.renderer.LabelTableCellRender;
import com.zyy.view.renderer.Theme;
import org.apache.commons.io.FilenameUtils;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;


/**
 * 输入模块的参数设置对话框，该对话框设置的是各个待分析的文件路径
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28 22:28
 */
public class InputModuleParameterDialog extends JDialog implements ActionListener {
    private final InputModuleComponent module;
    private final List<Parameter> parameterList;

    private final JTable parameterTable;

    /**
     * 构造方法，根据参数创建此类实例对象
     *
     * @param owner  {@link Window}
     * @param title  {@link String}
     * @param module {@link InputHeaderModule}
     */
    public InputModuleParameterDialog(Window owner, String title, InputModuleComponent module) {
        super(owner, title, ModalityType.APPLICATION_MODAL);

        this.module = module;
        this.parameterList = this.module.getWorkModule().getOutputedParameterList();

        this.setSize(600, 300);
        this.setLocationRelativeTo(owner);

        parameterTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(parameterTable);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        this.getContentPane().setLayout(new BorderLayout());
        this.getContentPane().add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 3));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        JButton addButton = new JButton(Application.getString("inputDialog.addFile"));
        addButton.setActionCommand("添加文件");
        JButton deleteButton = new JButton(Application.getString("inputDialog.delete"));
        deleteButton.setActionCommand("删除选中");
        JButton okButton = new JButton(Application.getString("inputDialog.okButton"));
        okButton.setActionCommand("确定更改");
        JButton cancelButton = new JButton(Application.getString("inputDialog.cancelButton"));
        cancelButton.setActionCommand("取消更改");

        addButton.addActionListener(this);
        deleteButton.addActionListener(this);
        okButton.addActionListener(this);
        cancelButton.addActionListener(this);

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        this.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        initContentPanel();

        fillParameters();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "添加文件" -> addNewRow();
            case "删除选中" -> deleteSelectedRows();
            case "确定更改" -> {
                boolean result = updateParameters();
                if (!result) {
                    JOptionPane.showMessageDialog(this,
                            Application.getString("inputDialog.submit.error"));
                } else {
                    dispose();
                }
            }
            case "取消更改" -> this.dispose();
        }
    }

    //删除选中的行
    private void deleteSelectedRows() {
        int[] rows = parameterTable.getSelectedRows();
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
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

    //添加一行新数据
    private void addNewRow() {
//        new String[]{"序号", "文件名", "备注"}
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        Object[] data = new Object[]{tableModel.getRowCount() + 1, "", ""};
        tableModel.addRow(data);
    }


    //更新参数项，根据各行数据，重新生成输出参数集合
    private boolean updateParameters() {
        if (parameterList == null) {
            return true;
        }

        List<Parameter> list = new ArrayList<>();
//        new String[]{"序号", "文件名", "备注"}
        TableModel model = parameterTable.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String value = (String) model.getValueAt(i, 1);
            String description = (String) model.getValueAt(i, 2);
            if (!new File(value).exists()) {
                return false;
            }
            Parameter parameter = new Parameter();
            parameter.setValue(value);
            parameter.setDefaultValue(FilenameUtils.getExtension(value));
            parameter.setDescription(description);
            list.add(parameter);
        }
        module.setOutputParameter(list);
        return true;
    }

    //向表格中填充各项参数
    private void fillParameters() {
        if (parameterList == null) {
            this.getContentPane().add(
                    new JLabel(Application.getString("inputDialog.fill.error")), BorderLayout.NORTH);
            dispose();
            return;
        }
//        new String[]{"序号", "文件名", "备注"}
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        for (int i = 0; i < parameterList.size(); i++) {
            Parameter parameter = parameterList.get(i);
            Object[] rowData = new Object[]{i + 1, parameter.getValue(),
                    parameter.getDescription()};
            tableModel.addRow(rowData);
        }
    }

    //初始化内容面板，根据所有的参数列表来进行设置
    private void initContentPanel() {
        String[] titles = new String[]{
                Application.getString("inputDialog.batchId"),
                Application.getString("inputDialog.fileName"),
                Application.getString("inputDialog.note")
        };
        parameterTable.setModel(new InputHeaderTableModel(new Object[][]{}, titles));
        parameterTable.setRowHeight(parameterTable.getRowHeight() + 8);
        parameterTable.setDragEnabled(false);
        parameterTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        parameterTable.setShowHorizontalLines(true);
        parameterTable.getTableHeader().setReorderingAllowed(false);
        parameterTable.setCellSelectionEnabled(true);
        parameterTable.setColumnSelectionAllowed(false);
        parameterTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        parameterTable.setSelectionBackground(Theme.viewSelectedBackground);
        parameterTable.setSelectionForeground(Theme.viewSelectedForeground);
        //当焦点从JTable移到其他地方，当前编辑的数据就会固定，使之不处于编辑状态，从而让其他控件可以访问这些输入，也就是立刻失焦。
        parameterTable.putClientProperty("terminateEditOnFocusLost", true);

        //设置第二列的宽度，即文件路径单元格，让其填充剩余空间
        TableColumnModel columnModel = parameterTable.getColumnModel();
        int column1Width = columnModel.getColumn(0).getPreferredWidth();
        int column3Width = columnModel.getColumn(2).getPreferredWidth();
        columnModel.getColumn(1).setPreferredWidth(getContentPane().getPreferredSize().width - column1Width - column3Width);
        //设置渲染器
        parameterTable.setDefaultRenderer(Object.class, new LabelTableCellRender());
        columnModel.getColumn(1).setCellEditor(new FileChooseTableCellEditor(new JTextField()));
    }
}
