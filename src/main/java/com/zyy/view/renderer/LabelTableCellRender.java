package com.zyy.view.renderer;

import com.zyy.utils.FileUtils;
import java.io.File;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import org.apache.commons.io.FilenameUtils;

/**
 * 普通的表格单元格渲染器，增加了鼠标放置上去后显示提示文本
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28
 */
public class LabelTableCellRender extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (column != 0 && value != null) {
            String labelString = value.toString();
            if (new File(labelString).isFile()) {
                //如果是文件，则表格的单元格中只显示文件名
                String fileName = FilenameUtils.getName(labelString);
                label.setText(fileName);
            }
            label.setToolTipText(labelString);
        } else {
            label.setToolTipText(null);
        }
        return label;
    }
}
