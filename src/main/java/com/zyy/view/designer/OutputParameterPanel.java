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
 * 输出参数设置面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 20:48
 */
public class OutputParameterPanel extends ParameterPanel{

//    <parameter>
//         <key/>
//         <defaultValue>gff</defaultValue>
//         <description>Gff3 feature file with all genomic annotations</description>
//         <flag>false</flag>
//         <selectedValues/>
//    </parameter>

    @Override
    protected void initTable() {
        String[] titles = new String[]{
                Application.getString("outputParaPanel.id"),
                Application.getString("outputParaPanel.format"),
                Application.getString("outputParaPanel.desc")
        };
        String[] titleToolTip = new String[]{
                Application.getString("outputParaPanel.idTip"),
                Application.getString("outputParaPanel.formatTip"),
                Application.getString("outputParaPanel.descTip")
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
        //  new String[]{"序号", "格式", "说明"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        Object[] data = new Object[]{tableModel.getRowCount() + 1, "", ""};
        tableModel.addRow(data);
    }

    @Override
    public boolean invalidParameters() {
        if (table.getRowCount() <= 0) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("outputParaPanel.error0"));
            return true;
        }
        //new String[]{"序号", "格式", "说明"};
        TableModel model = table.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String defaultValue = (String) model.getValueAt(i, 1);
            if (StringUtils.isEmpty(defaultValue)) {
                JOptionPane.showMessageDialog(this,
                        Application.getString("outputParaPanel.error1") + (i+1) +
                                Application.getString("outputParaPanel.error2"));
                return true;
            }
        }
        return false;
    }

    @Override
    public void createParameterElement(Element parentElement){
        Element outputsElement = new Element("outputs");
        parentElement.addContent(outputsElement);

        //new String[]{"序号", "格式", "说明"};
        TableModel model = table.getModel();
        int count = model.getRowCount();
        for (int i = 0; i < count; i++) {
            String defaultValue = (String) model.getValueAt(i, 1);
            String description = (String) model.getValueAt(i, 2);

            Element parameterElement = new Element("parameter");
            outputsElement.addContent(parameterElement);

            Element keyElement = new Element("key");
            Element flagElement = new Element("flag");
            Element defaultElement = new Element("defaultValue");
            Element selectedValuesElement = new Element("selectedValues");
            Element descriptionElement = new Element("description");
            Element selectedElement = new Element("selected");

            keyElement.setText("");
            flagElement.setText("false");
            defaultElement.setText(defaultValue);
            selectedValuesElement.setText("");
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
        //new String[]{"序号", "格式", "说明"};
        DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
        List<Parameter> parameterList = moduleInfo.getOutputList();
        for (int i = 0; i < parameterList.size(); i++) {
            Parameter parameter = parameterList.get(i);
            Object[] data = new Object[]{
                    i + 1,
                    parameter.getDefaultValue(),
                    parameter.getDescription(),
            };
            tableModel.addRow(data);
        }
    }
}
