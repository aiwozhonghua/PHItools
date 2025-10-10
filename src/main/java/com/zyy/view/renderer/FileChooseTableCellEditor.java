package com.zyy.view.renderer;


import com.zyy.utils.Application;

import javax.swing.DefaultCellEditor;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

import static com.zyy.utils.Application.fileChooser;

/**
 * 能够弹出文本选择框的表格单元格编辑器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/28
 */
public class FileChooseTableCellEditor extends DefaultCellEditor {

    //构造方法，创建此类实例对象
    public FileChooseTableCellEditor(JTextField textField) {
        super(textField);
        clickCountToStart = 1;

        textField.setEditable(false);
        textField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chooseFile();
            }
        });

        fileChooser.setDialogTitle(Application.getString("fileChooseTableCellEditor.title"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
    }

    //选择文件，并通知单元格停止编辑
    private void chooseFile() {
        fileChooser.setSelectedFile(new File(delegate.getCellEditorValue().toString()));
        int option = fileChooser.showOpenDialog(editorComponent);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (file != null) {
                delegate.setValue(file.getPath());
                editorComponent.setToolTipText(file.getPath());
            }
        }
        stopCellEditing();
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        JComponent component = (JComponent) super.getTableCellEditorComponent(table, value, isSelected, row, column);
        component.setToolTipText(value.toString());
        return component;

    }
}
