package com.zyy.view.renderer;

import com.zyy.flow.Parameter;

import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.util.List;

/**
 * 参数表格的单元格渲染器，根据不同的列以及同一列但不同表示方式设置单元格展示形式
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/26
 */
public class ParameterTableCellRender extends DefaultTableCellRenderer {
    private final List<Parameter> parameterList;

    public ParameterTableCellRender(List<Parameter> parameterList){
        this.parameterList = parameterList;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        this.setToolTipText(null);
        if (row == table.getSelectedRow()) {
            //如果是选中的行
            this.setBackground(table.getSelectionBackground());
            this.setForeground(table.getSelectionForeground());
        }else{
            //如果不是被选中的行
            this.setBackground(table.getBackground());
            this.setForeground(table.getForeground());
        }
        if (parameterList == null || parameterList.isEmpty()) {
            return this;
        }
        //new String[]{"序号", "使用", "参数名", "参数值", "说明"}
        if (column == 1) {
            //标识是否被选中的列，用复选框来表示
            return getCheckBox(table, (Boolean) value, row);
        } else if (column == 3 && parameterList.get(row).isFlag()) {
            //该参数项不需要设定值，所以参数值这一列设置为“--”
            setValue("--");
        } else if (column == 4) {
            //这一列是参数说明，加上提示
            setToolTipText(value.toString());
        }
        return this;
    }

    //生成一个JCheckBox组件
    private static JCheckBox getCheckBox(JTable table, Boolean value, int row) {
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(value);
        if (row == table.getSelectedRow()) {
            //如果是选中的行
            checkBox.setBackground(table.getSelectionBackground());
            checkBox.setForeground(table.getSelectionForeground());
        }else{
            //如果不是被选中的行
            checkBox.setBackground(table.getBackground());
            checkBox.setForeground(table.getForeground());
        }
        return checkBox;
    }
}
