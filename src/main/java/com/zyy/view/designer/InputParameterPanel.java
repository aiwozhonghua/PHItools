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
 * 输入参数的设置面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 16:57
 */
public class InputParameterPanel extends ParameterPanel {

//    <inputs>
//            <parameter>
//                <key>-i</key>
//                <defaultValue>fasta</defaultValue>
//    <description>Input genome file in fasta or genbank format.</description>
//                <flag>false</flag>
//                <selectedValues>fasta,fa,gb,gbk,genbank</selectedValues>
//            </parameter>
//        </inputs>

    @Override
    protected void initTable() {
        String[] titles = new String[]{
                Application.getString("inputParaPanel.id"),
                Application.getString("inputParaPanel.key"),
                Application.getString("inputParaPanel.defaultValue"),
                Application.getString("inputParaPanel.format"),
                Application.getString("inputParaPanel.desc")
        };
        String[] titleToolTip = new String[]{
                Application.getString("inputParaPanel.idTip"),
                Application.getString("inputParaPanel.keyTip"),
                Application.getString("inputParaPanel.defaultValueTip"),
                Application.getString("inputParaPanel.formatTip"),
                Application.getString("inputParaPanel.descTip")
        };
        DefaultTableModel defaultTableModel = new ParameterTableModel(new Object[][]{}, titles);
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
    }

    @Override
    protected void addParameter() {
        //  new String[]{"序号", "参数名", "默认值", "格式", "说明"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        Object[] data = new Object[]{tableModel.getRowCount() + 1, "", "", "", ""};
        tableModel.addRow(data);
    }

    @Override
    public boolean invalidParameters() {
        if (table.getRowCount() <= 0) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("inputParaPanel.error0"));
            return true;
        }
        //new String[]{"序号", "参数名", "默认值", "格式", "说明"};
        TableModel model = table.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String defaultValue = (String) model.getValueAt(i, 2);
            String selectedValues = (String) model.getValueAt(i, 3);
            if (StringUtils.isEmpty(defaultValue)) {
                JOptionPane.showMessageDialog(this,
                        Application.getString("inputParaPanel.error1") + (i+1) +
                                Application.getString("inputParaPanel.error2"));
                return true;
            }
            if (StringUtils.isEmpty(selectedValues)) {
                JOptionPane.showMessageDialog(this,
                        Application.getString("inputParaPanel.error1") + (i+1) +
                                Application.getString("inputParaPanel.error3"));
                return true;
            }
        }
        return false;
    }

    @Override
    public void createParameterElement(Element parentElement) {
        Element inputsElement = new Element("inputs");
        parentElement.addContent(inputsElement);

        //new String[]{"序号", "参数名", "默认值", "格式", "说明"};
        TableModel model = table.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String key = (String) model.getValueAt(i, 1);
            String defaultValue = (String) model.getValueAt(i, 2);
            String selectedValues = (String) model.getValueAt(i, 3);
            String description = (String) model.getValueAt(i, 4);

            Element parameterElement = new Element("parameter");
            inputsElement.addContent(parameterElement);

            Element keyElement = new Element("key");
            Element flagElement = new Element("flag");
            Element defaultElement = new Element("defaultValue");
            Element selectedValuesElement = new Element("selectedValues");
            Element descriptionElement = new Element("description");
            Element selectedElement = new Element("selected");

            keyElement.setText(key);
            flagElement.setText("false");
            defaultElement.setText(defaultValue);
            selectedValuesElement.setText(selectedValues);
            descriptionElement.setText(description);
            selectedElement.setText("true");

            parameterElement.addContent(keyElement);
            parameterElement.addContent(defaultElement);
            parameterElement.addContent(descriptionElement);
            parameterElement.addContent(flagElement);
            parameterElement.addContent(selectedValuesElement);
            parameterElement.addContent(selectedElement);
        }
    }

    @Override
    public void setModuleInfo(ModuleInfo moduleInfo) {
        if (moduleInfo == null) {
            return;
        }
        //new String[]{"序号", "参数名", "默认值", "格式", "说明"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        List<Parameter> parameterList = moduleInfo.getInputList();
        for (int i = 0; i < parameterList.size(); i++) {
            Parameter parameter = parameterList.get(i);
            Object[] data = new Object[]{
                    i + 1,
                    parameter.getKey(),
                    parameter.getDefaultValue(),
                    StringUtils.mergeStringArray(parameter.getSelectedValues(), ","),
                    parameter.getDescription(),
            };
            tableModel.addRow(data);
        }
    }
}
