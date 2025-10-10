package com.zyy.view.designer;

import com.zyy.flow.ModuleInfo;
import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import org.jdom2.Element;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 输出目录和前缀的参数设置面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 20:54
 */
public class OutputAndPrefixParameterPanel extends ParameterPanel {

//        <outputDir>
//            <key>-o</key>
//            <defaultValue/>
//            <description>Directory to write the output to.</description>
//            <flag>false</flag>
//            <selectedValues/>
//        </outputDir>
//        <prefix>
//            <key>-p</key>
//            <defaultValue>pharokka</defaultValue>
//            <description>Prefix for output files. This is not required.</description>
//            <flag>false</flag>
//            <selectedValues/>
//        </prefix>

    @Override
    protected void initTable() {
        String[] titles = new String[]{
                Application.getString("opPanel.id"),
                Application.getString("opPanel.type"),
                Application.getString("opPanel.key"),
                Application.getString("opPanel.defaultValue"),
                Application.getString("opPanel.desc"),
        };
        String[] titleToolTip = new String[]{
                Application.getString("opPanel.idTip"),
                Application.getString("opPanel.typeTip"),
                Application.getString("opPanel.keyTip"),
                Application.getString("opPanel.defaultValueTip"),
                Application.getString("opPanel.descTip")
        };
        DefaultTableModel defaultTableModel = new DefaultTableModel(new Object[][]{}, titles) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column > 1;
            }
        };
        table.setModel(defaultTableModel);
        table.getTableHeader().addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int colIndex = table.getTableHeader().getColumnModel()
                        .getColumnIndexAtX(e.getX());
                if (colIndex < 0 || colIndex >= table.getColumnCount()) {
                    return;
                }
                int realIndex = table.getTableHeader().getColumnModel().getColumn(colIndex).getModelIndex();
                if (realIndex < 0 || realIndex >= titleToolTip.length) {
                    return;
                }
                table.getTableHeader().setToolTipText(titleToolTip[realIndex]);
            }
        });
        DefaultTableCellRenderer tableCellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                if (StringUtils.isEmpty(value.toString())) {
                    setToolTipText(null);
                } else {
                    setToolTipText(value.toString());
                }
                int[] selectedRows = table.getSelectedRows();
                boolean rowSelected = false;
                for (int selectedRow : selectedRows) {
                    if (row == selectedRow) {
                        rowSelected = true;
                        break;
                    }
                }
                if (rowSelected) {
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
        addParameter();
        //只有两个参数项要设置，不可删除，也不可添加
        addButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    @Override
    protected void addParameter() {
//  new String[]{"序号", "参数项", "参数名", "默认值", "说明"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        Object[] data = new Object[]{tableModel.getRowCount() + 1,
                Application.getString("opPanel.type.output"), "", "", ""};
        tableModel.addRow(data);
        data = new Object[]{tableModel.getRowCount() + 1,
                Application.getString("opPanel.type.prefix"), "", "", ""};
        tableModel.addRow(data);
    }

    @Override
    public boolean invalidParameters() {
        if (table.getRowCount() <= 0) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("opPanel.error0"));
            return true;
        }
        return false;
    }

    @Override
    public void clearInfos() {
        super.clearInfos();
        addParameter();
    }

    @Override
    public void createParameterElement(Element parentElement) {
        Element outputDirElement = new Element("outputDir");
        Element prefixElement = new Element("prefix");
        parentElement.addContent(outputDirElement);
        parentElement.addContent(prefixElement);

        //new String[]{"序号", "参数项", "参数名", "默认值", "说明"};
        TableModel model = table.getModel();
        String outputDirKey = (String) model.getValueAt(0, 2);
        String outputDirDefaultValue = (String) model.getValueAt(0, 3);
        String outputDirDescription = (String) model.getValueAt(0, 4);

        String prefixKey = (String) model.getValueAt(1, 2);
        String prefixDefaultValue = (String) model.getValueAt(1, 3);
        String prefixDescription = (String) model.getValueAt(1, 4);

        //输出目录参数
        createParameter(outputDirKey, outputDirDefaultValue, outputDirDescription, outputDirElement);
        createParameter(prefixKey, prefixDefaultValue, prefixDescription, prefixElement);
    }

    @Override
    public void setModuleInfo(ModuleInfo moduleInfo) {
        if (moduleInfo == null) {
            return;
        }
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        fillParameter(tableModel, moduleInfo.getOutputDirParameter(), 0);
        fillParameter(tableModel, moduleInfo.getPrefixParameter(), 1);

    }

    //根据Parameter对象填充表格
    private void fillParameter(DefaultTableModel model, Parameter parameter, int row) {
        //new String[]{"序号", "参数项", "参数名", "默认值", "说明"};
        model.setValueAt(parameter.getKey(), row, 2);
        model.setValueAt(parameter.getDefaultValue(), row, 3);
        model.setValueAt(parameter.getDescription(), row, 4);
    }

    //向指定节点中添加子节点
    private void createParameter(String key, String defaultValue, String description, Element element) {
        Element keyElement = new Element("key");
        Element flagElement = new Element("flag");
        Element defaultElement = new Element("defaultValue");
        Element selectedValuesElement = new Element("selectedValues");
        Element descriptionElement = new Element("description");
        Element selectedElement = new Element("selected");

        keyElement.setText(key);
        flagElement.setText("false");
        defaultElement.setText(defaultValue);
        selectedValuesElement.setText("");
        descriptionElement.setText(description);
        selectedElement.setText("true");

        element.addContent(keyElement);
        element.addContent(defaultElement);
        element.addContent(descriptionElement);
        element.addContent(flagElement);
        element.addContent(selectedValuesElement);
        element.addContent(selectedElement);
    }
}
