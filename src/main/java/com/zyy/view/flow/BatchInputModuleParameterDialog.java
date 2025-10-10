package com.zyy.view.flow;

import com.zyy.flow.BatchInputHeaderModule;
import com.zyy.flow.InputHeaderModule;
import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.view.module.BatchInputModuleComponent;
import com.zyy.view.renderer.FileChooseTableCellEditor;
import com.zyy.view.renderer.InputHeaderTableModel;
import com.zyy.view.renderer.LabelTableCellRender;
import com.zyy.view.renderer.Theme;
import org.apache.commons.io.FilenameUtils;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/**
 * 设置批次输入模块的对话框
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/1/24 15:01
 */
public class BatchInputModuleParameterDialog extends JDialog implements ActionListener {
    private final BatchInputModuleComponent module;
    private final List<List<Parameter>> batchParameterList;

    private final JTable parameterTable;
    private int selectedCol = -1;

    /**
     * 构造方法，根据参数创建此类实例对象
     *
     * @param owner  {@link Window}
     * @param title  {@link String}
     * @param module {@link InputHeaderModule}
     */
    public BatchInputModuleParameterDialog(Window owner, String title, BatchInputModuleComponent module) {
        super(owner, title, ModalityType.APPLICATION_MODAL);

        this.module = module;
        this.batchParameterList = ((BatchInputHeaderModule) this.module.getWorkModule()).getBatchParameterList();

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
        JButton batchUpdateButton = new JButton(Application.getString("batchInputDialog.updateButton"));
        batchUpdateButton.setActionCommand("批量修改");
        JButton deleteColButton = new JButton(Application.getString("batchInputDialog.deleteCol"));
        deleteColButton.setActionCommand("删除选中列");
        JButton addRowButton = new JButton(Application.getString("batchInputDialog.addRow"));
        addRowButton.setActionCommand("添加一行");
        JButton deleteRowButton = new JButton(Application.getString("batchInputDialog.deleteRow"));
        deleteRowButton.setActionCommand("删除选中行");
        JButton okButton = new JButton(Application.getString("batchInputDialog.okButton"));
        okButton.setActionCommand("确定更改");
        JButton cancelButton = new JButton(Application.getString("batchInputDialog.cancelButton"));
        cancelButton.setActionCommand("取消更改");

        batchUpdateButton.addActionListener(this);
        deleteColButton.addActionListener(this);
        addRowButton.addActionListener(this);
        deleteRowButton.addActionListener(this);
        okButton.addActionListener(this);
        cancelButton.addActionListener(this);

        buttonPanel.add(batchUpdateButton);
        buttonPanel.add(addRowButton);
        buttonPanel.add(deleteRowButton);
        buttonPanel.add(deleteColButton);
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        this.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        JButton addColButton = new JButton(UIManager.getIcon("FileChooser.newFolderIcon"));
        addColButton.setToolTipText(Application.getString("batchInputDialog.addColTip"));
        addColButton.setActionCommand("添加一列");
        addColButton.addActionListener(this);
        this.getContentPane().add(addColButton, BorderLayout.EAST);

        initContentPanel();

        fillParameters();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "添加一列" -> addNewCol(Application.getString("batchInputDialog.newColName") + parameterTable.getColumnCount());
            case "批量修改" -> batchSelectFiles();
            case "删除选中列" -> deleteSelectedCol();
            case "添加一行" -> addNewRow();
            case "删除选中行" -> deleteSelectedRows();
            case "确定更改" -> submitData();
            case "取消更改" -> this.dispose();
        }
    }

    //提交数据
    private void submitData() {
        boolean result = updateParameters();
        if (!result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("batchInputDialog.submit.error"));
        } else {
            dispose();
        }
    }

    //根据选择的某列，通过多选文件来批量修改这一列，如果只选择一个文件，
    //表示用这个文件来填充该列
    private void batchSelectFiles() {
        //如果没有选中一列，或者即便标识选中了一列，但该列实际上没被全部选中，都放弃
        if (selectedCol == -1) {
            return;
        }
        for (int i = 0; i < parameterTable.getRowCount(); i++) {
            if (!parameterTable.isCellSelected(i, selectedCol)) {
                return;
            }
        }
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("batchInputDialog.batchSelect.title"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(true);
        int option = fileChooser.showOpenDialog(parameterTable);
        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] files = fileChooser.getSelectedFiles();
        if (files == null || files.length == 0) {
            JOptionPane.showMessageDialog(parameterTable,
                    Application.getString("batchInputDialog.batchSelect.error"));
            return;
        }
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        //调整行数，如果选中文件过多，则添加新行，如果选中文件过少，则剩下的行补充为“”
        Vector<Object> colData = new Vector<>();
        for (File file : files) {
            colData.add(file.getPath());
        }
        int fileCount = files.length;
        int rowCount = tableModel.getRowCount();
        if (fileCount > rowCount) {
            //如果选择文件数比当前行数多，则新建行
            for (int i = 0; i < fileCount - rowCount; i++) {
                addNewRow();
            }
        } else if (fileCount == 1) {
            //如果只选择了一个文件，则利用这个文件来填充这一列
            for (int i = 1; i < tableModel.getRowCount(); i++) {
                colData.add(colData.getFirst());
            }
        }else if (fileCount < rowCount) {
            //如果文件数少于当前行数，则追加“”以与当前行数相同
            for (int i = 0; i < rowCount - fileCount; i++) {
                colData.add("");
            }
        }
        //处理好数据后，将选中的列进行数据更新
        for (int i = 0; i < colData.size(); i++) {
            tableModel.setValueAt(colData.get(i), i, selectedCol);
        }
    }

    //删除选中列
    private void deleteSelectedCol() {
        //首先判断是否选中一列
        if (selectedCol == -1) {
            return;
        }
        for (int i = 0; i < parameterTable.getRowCount(); i++) {
            if (!parameterTable.isCellSelected(i, selectedCol)) {
                return;
            }
        }
        if (parameterTable.getColumnCount() - 1 == 1) {
            //如果列数量减1就剩1列，表示这是最后一列，不用删除，只需要将行数据清空就行
            deleteSelectedRows();
            return;
        }
        //将除要删除的列的数据重新拷贝一份，然后更新表格
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        Object[][] values = new Object[tableModel.getRowCount()][tableModel.getColumnCount()-1];
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            boolean afterSelectedCol = false;
            for (int col = 0; col < tableModel.getColumnCount(); col++) {
                if (col == selectedCol) {
                    afterSelectedCol = true;
                    continue;
                }
                values[row][afterSelectedCol ? col - 1 : col] = tableModel.getValueAt(row, col);
            }
        }
        updateTable(values);

        //更新后将选中的列索引置为-1，以示不可用
        parameterTable.clearSelection();
        selectedCol = -1;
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
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        int colNum = tableModel.getColumnCount();
        Object[] data = new Object[colNum];
        data[0] = tableModel.getRowCount() + 1;
        for (int i = 1; i < data.length; i++) {
            data[i] = "";
        }
        tableModel.addRow(data);
    }

    //添加一列新数据
    private void addNewCol(String colName) {
        DefaultTableModel tableModel = (DefaultTableModel) parameterTable.getModel();
        Vector<Object> colVector = new Vector<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            colVector.add("");
        }
        tableModel.addColumn(colName, colVector);
        TableColumnModel columnModel = parameterTable.getColumnModel();
        for (int i = 1; i < columnModel.getColumnCount(); i++) {
            columnModel.getColumn(i).setPreferredWidth(200);
            columnModel.getColumn(i)
                    .setCellEditor(new FileChooseTableCellEditor(new JTextField()));
        }
    }


    //更新参数项，根据各行数据，重新生成输出参数集合
    private boolean updateParameters() {
        List<List<Parameter>> batchList = new ArrayList<>();
        TableModel model = parameterTable.getModel();
        int rowCount = model.getRowCount();
        int colCount = model.getColumnCount();
        if (colCount <= 1) {
            module.setBatchParameter(batchList);
            return true;
        }
        for (int row = 0; row < rowCount; row++) {
            //每一行是一个批次
            List<Parameter> parameterList = new ArrayList<>();
            for (int col = 1; col < colCount; col++) {
                //每一列是一个文件
                String value = (String) model.getValueAt(row, col);
                if (!FileUtils.existFile(value)) {
                    return false;
                }
                Parameter parameter = new Parameter();
                parameter.setValue(value);
                parameter.setDefaultValue(FilenameUtils.getExtension(value));
                parameterList.add(parameter);
            }
            batchList.add(parameterList);
        }
        module.setBatchParameter(batchList);
        return true;
    }

    //向表格中初始化填充各项参数
    private void fillParameters() {
        if (batchParameterList == null) {
            this.getContentPane().add(
                    new JLabel(Application.getString("batchInputDialog.fill.error")), BorderLayout.NORTH);
            return;
        } else if (batchParameterList.isEmpty()) {
            return;
        }

        Object[][] values = new Object[batchParameterList.size()][batchParameterList.getFirst().size()+1];
        List<Parameter> parameters;
        for (int i = 0; i < batchParameterList.size(); i++) {
            parameters = batchParameterList.get(i);
            values[i][0] = i + 1;
            for (int j = 0; j < parameters.size(); j++) {
                Parameter parameter = parameters.get(j);
                values[i][j + 1] = parameter.getValue();
            }
        }
        updateTable(values);
    }

    //根据内容和标题重新生成表格数据模型，然后更新表格
    private void updateTable(Object[][] values){
        if (values == null) {
            return;
        }
        //需要根据每批数据有多少文件来动态创建一列
        String[] titles = new String[]{
                Application.getString("batchInputDialog.batchId"),
                Application.getString("batchInputDialog.firstCol")
        };
        DefaultTableModel tableModel = new InputHeaderTableModel(new Object[][]{}, titles);
        parameterTable.setModel(tableModel);
        if (values[0].length > 1) {
            for (int j = 2; j < values[0].length; j++) {
                addNewCol(Application.getString("batchInputDialog.newColName") + j);
            }
        }
        for (Object[] value : values) {
            tableModel.addRow(value);
        }

        TableColumnModel columnModel = parameterTable.getColumnModel();
        for (int col = 1; col < columnModel.getColumnCount(); col++) {
            columnModel.getColumn(col).setPreferredWidth(200);
            columnModel.getColumn(col).setCellEditor(new FileChooseTableCellEditor(new JTextField()));
        }
    }

    //初始化内容面板，根据所有的参数列表来进行设置
    private void initContentPanel() {
        String[] titles = new String[]{
                Application.getString("batchInputDialog.batchId"),
                Application.getString("batchInputDialog.firstCol")
        };
        parameterTable.setModel(new InputHeaderTableModel(new Object[][]{}, titles));
        parameterTable.setRowHeight(parameterTable.getRowHeight() + 8);
        parameterTable.setDragEnabled(false);
        parameterTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        parameterTable.setShowHorizontalLines(true);
        parameterTable.getTableHeader().setReorderingAllowed(false);
        parameterTable.setCellSelectionEnabled(true);
        parameterTable.setColumnSelectionAllowed(true);
        parameterTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        parameterTable.setSelectionBackground(Theme.viewSelectedBackground);
        parameterTable.setSelectionForeground(Theme.viewSelectedForeground);
        //当焦点从JTable移到其他地方，当前编辑的数据就会固定，使之不处于编辑状态，从而让其他控件可以访问这些输入，也就是立刻失焦。
        parameterTable.putClientProperty("terminateEditOnFocusLost", true);

        //设置第二列的宽度，即文件路径单元格，让其填充剩余空间
        TableColumnModel columnModel = parameterTable.getColumnModel();
        columnModel.getColumn(1).setPreferredWidth(200);
        //设置渲染器
        parameterTable.setDefaultRenderer(Object.class, new LabelTableCellRender());
        columnModel.getColumn(1).setCellEditor(new FileChooseTableCellEditor(new JTextField()));

        //给表头添加鼠标按键监听器
        parameterTable.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedCol = -1;
                JTableHeader header = (JTableHeader) e.getSource();
                int pickCol = header.columnAtPoint(e.getPoint());
                if (pickCol > 0 && pickCol < header.getColumnModel().getColumnCount()) {
                    parameterTable.clearSelection();
                    parameterTable.setColumnSelectionInterval(pickCol, pickCol);
                    selectedCol = pickCol;
                    if (parameterTable.getRowCount() > 0) {
                        parameterTable.setRowSelectionInterval(0, parameterTable.getRowCount()-1);
                    }
                }
            }
        });
    }
}
