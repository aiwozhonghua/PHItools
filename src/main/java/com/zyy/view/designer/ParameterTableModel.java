package com.zyy.view.designer;

import javax.swing.table.DefaultTableModel;

public class ParameterTableModel extends DefaultTableModel {

    //构造方法
    public ParameterTableModel(Object[][] objects, String[] strings) {
        super(objects, strings);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        //第一项序号不可编辑
        return columnIndex != 0;
    }
}