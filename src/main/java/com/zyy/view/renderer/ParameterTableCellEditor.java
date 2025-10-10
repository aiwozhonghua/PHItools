package com.zyy.view.renderer;

import com.zyy.flow.Parameter;

import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.EventObject;
import java.util.List;

/**
 * 设置模块参数的表格所用的表格单元格编辑器，每列单元格编辑器均不相同，
 * 需要根据不同的参数来调整各个单元格的编辑方式。<br/>
 * 如部分参数值有固定选项，以下拉列表的方式选择；<br/>
 * 部分参数值没有固定选项，手动输入参数值；<br/>
 * 并且有些参数没有参数项，需要设置其不可编辑，并且显示为“--”。
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/25
 */
public class ParameterTableCellEditor extends DefaultCellEditor {
    private final List<Parameter> parameterList;

    /**
     * 构造方法，创建此类实例对象
     * @param comboBox {@link JComboBox}
     * @param parameterList {@link List<Parameter>}
     */
    public ParameterTableCellEditor(JComboBox<?> comboBox, List<Parameter> parameterList) {
        super(comboBox);
        this.parameterList = parameterList;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        if (parameterList == null || parameterList.isEmpty()) {
            return super.getTableCellEditorComponent(table, value, isSelected, row, column);
        }
        //new String[]{"序号", "使用", "参数名", "参数值", "说明"}
        //参数值，如果不需要参数，如果参数是限定了几个备选的，以及可以自定义的输入的
        Parameter parameter = parameterList.get(row);
        //如果是第三列
        if (parameter.isFlag()) {
            //如果是不需要值的参数
            JTextField flagTextField = new JTextField("--");
            flagTextField.setEditable(false);
            flagTextField.setEnabled(false);
            return flagTextField;
        } else if (parameter.getSelectedValues() == null || parameter.getSelectedValues().length == 0) {
            //该参数需要自行设置，没有供选择的项
            return createTextField(value);
        } else {
            //否则就是下拉列表
            return createComboBox(value, parameter.getSelectedValues());
        }
    }

    //创建一个文本域组件,这段代码复制了DefaultCellEditor类中构造方法中创建文本域组件的代码
    private JTextField createTextField(Object value){
        JTextField textField = new JTextField(value.toString());
        this.clickCountToStart = 2;
        delegate = new EditorDelegate() {
            public void setValue(Object value) {
                textField.setText((value != null) ? value.toString() : "");
            }

            public Object getCellEditorValue() {
                return textField.getText();
            }
        };
        textField.addActionListener(delegate);
        return textField;
    }

    //创建一个下拉列表框，这段代码复制了DefaultCellEditor类中构造方法中创建下拉列表框的代码
    private JComboBox<String> createComboBox(Object value, String[] items){
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.putClientProperty("JComboBox.isTableCellEditor", Boolean.TRUE);
        delegate = new EditorDelegate() {
            public void setValue(Object value) {
                comboBox.setSelectedItem(value);
            }

            public Object getCellEditorValue() {
                return comboBox.getSelectedItem();
            }

            public boolean shouldSelectCell(EventObject anEvent) {
                if (anEvent instanceof MouseEvent e) {
                    return e.getID() != MouseEvent.MOUSE_DRAGGED;
                }
                return true;
            }
            public boolean stopCellEditing() {
                if (comboBox.isEditable()) {
                    // Commit edited value.
                    comboBox.actionPerformed(new ActionEvent(
                            ParameterTableCellEditor.this, 0, ""));
                }
                return super.stopCellEditing();
            }
        };
        comboBox.setSelectedItem(value);
        comboBox.addActionListener(delegate);
        return comboBox;
    }
}
