package com.zyy.view.renderer;

import javax.swing.table.DefaultTableModel;

/**
 * 参数表格的数据模型类，主要用来设置哪些单元格不能被编辑
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/25
 */
public class ParameterTableModel extends DefaultTableModel {

    //构造方法
    public ParameterTableModel(Object[][] objects, String[] strings) {
        super(objects, strings);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
//        new String[]{"序号", "使用", "参数名", "参数值", "说明"}
        return columnIndex != 0 && columnIndex != 2 && columnIndex != 4;
    }
}
