package com.zyy.view.designer;

import com.zyy.flow.ModuleInfo;
import com.zyy.flow.Parameter;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import org.jdom2.Element;

import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 除了输入、输出、输出目录、前缀之外，关于模块运行时的控制参数面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 16:01
 */
public class RunParameterPanel extends ParameterPanel {

    //    <!--        <parameters>-->
//    <!--            <parameter>-->
//    <!--                <key></key>-->
//    <!--                <defaultValue></defaultValue>-->
//    <!--                <description></description>-->
//    <!--                <flag></flag>-->
//    <!--                <selectedValues></selectedValues>-->
//                        <selected>false</selected>
//    <!--            </parameter>-->
//    <!--        </parameters>-->

    @Override
    protected void initTable() {
        String[] titles = new String[]{
                Application.getString("runParaPanel.id"),
                Application.getString("runParaPanel.key"),
                Application.getString("runParaPanel.flag"),
                Application.getString("runParaPanel.defaultValue"),
                Application.getString("runParaPanel.option"),
                Application.getString("runParaPanel.desc"),
                Application.getString("runParaPanel.defaultUsed")
        };
        String[] titleToolTip = new String[]{
                Application.getString("runParaPanel.idTip"),
                Application.getString("runParaPanel.keyTip"),
                Application.getString("runParaPanel.flagTip"),
                Application.getString("runParaPanel.defaultValueTip"),
                Application.getString("runParaPanel.optionTip"),
                Application.getString("runParaPanel.descTip"),
                Application.getString("runParaPanel.defaultUsedTip")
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
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JComponent component;
                if (column == 2 || column == 6) {
                    JCheckBox checkBox = new JCheckBox();
                    checkBox.setSelected((Boolean) value);
                    component = checkBox;
                } else {
                    component = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setHorizontalAlignment(JLabel.CENTER);
                }
                if (StringUtils.isEmpty(value.toString())) {
                    component.setToolTipText(null);
                } else {
                    component.setToolTipText(value.toString());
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
                    component.setBackground(table.getSelectionBackground());
                    component.setForeground(table.getSelectionForeground());
                } else {
                    component.setBackground(table.getBackground());
                    component.setForeground(table.getForeground());
                }
                return component;
            }
        };
        table.setDefaultRenderer(Object.class, tableCellRenderer);
        //设置最后一列为复选框编辑器
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(2).setCellEditor(new DefaultCellEditor(new JCheckBox()));
        columnModel.getColumn(6).setCellEditor(new DefaultCellEditor(new JCheckBox()));
    }

    @Override
    protected void addParameter() {
        //  new String[]{"序号", "参数名", "默认值", "可选参数", "说明", "默认选用"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        Object[] data = new Object[]{tableModel.getRowCount() + 1, "", true, "", "", "", true};
        tableModel.addRow(data);
    }

    @Override
    public boolean invalidParameters() {
        //new String[]{"序号", "参数名", "参数值", "默认值", "可选参数", "说明", "默认选用"};
        //均可为空，不必检查
        return false;
    }

    @Override
    public  void createParameterElement(Element parentElement){
        //new String[]{"序号", "参数名", "参数值", "默认值", "可选参数", "说明", "默认选用"};
        Element parametersElement = new Element("parameters");
        parentElement.addContent(parametersElement);

        TableModel model = table.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String key = (String) model.getValueAt(i, 1);
            String flag = String.valueOf(model.getValueAt(i, 2));
            String defaultValue = (String) model.getValueAt(i, 3);
            String selectedValues = (String) model.getValueAt(i, 4);
            String description = (String) model.getValueAt(i, 5);
            String selected = String.valueOf(model.getValueAt(i, 6));

            Element parameterElement = new Element("parameter");
            parametersElement.addContent(parameterElement);

            Element keyElement = new Element("key");
            Element flagElement = new Element("flag");
            Element defaultElement = new Element("defaultValue");
            Element selectedValuesElement = new Element("selectedValues");
            Element descriptionElement = new Element("description");
            Element selectedElement = new Element("selected");

            keyElement.setText(key);
            flagElement.setText(flag);
            defaultElement.setText(defaultValue);
            selectedValuesElement.setText(selectedValues);
            descriptionElement.setText(description);
            selectedElement.setText(selected);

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
        //new String[]{"序号", "参数名", "参数值", "默认值", "可选参数", "说明", "默认选用"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        List<Parameter> parameterList = moduleInfo.getParameterList();
        for (int i = 0; i < parameterList.size(); i++) {
            Parameter parameter = parameterList.get(i);
            Object[] data = new Object[]{
                    i + 1,
                    parameter.getKey(),
                    parameter.isFlag(),
                    parameter.getDefaultValue(),
                    StringUtils.mergeStringArray(parameter.getSelectedValues(), ","),
                    parameter.getDescription(),
                    parameter.isSelected()
            };
            tableModel.addRow(data);
        }
    }
}
