package com.zyy.view.renderer;

import javax.swing.table.DefaultTableModel;

/**
 * 设置输入头模块分析文件列表的表格模型
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28
 */
public class InputHeaderTableModel extends DefaultTableModel {
    //构造方法
    public InputHeaderTableModel(Object[][] objects, String[] strings) {
        super(objects, strings);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
//        new String[]{"序号", "文件名", "备注"}
        return columnIndex != 0;
    }
}
