package com.zyy.view.file;

import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.LabelTableCellRender;
import com.zyy.view.renderer.ZyyBioTheme;
import org.biojava.nbio.genome.App;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 用于批量重命名或合并文件的工具窗口
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/2/4 11:00
 */
public class FileTreatFrame extends JFrame implements ActionListener {

    boolean isBusy = false;

    private JTable fileTable;
    private JTextField prefixTextField;
    private JTextField targetFolderTextField;
    private JTextField filePathTextField;

    /**
     * 构造方法，创建此类实例对象
     */
    public FileTreatFrame() {
        this.setSize(600, 400);
        this.setLocationRelativeTo(null);
        this.setTitle(Application.getString("fileTreatFrame.title"));
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        this.getContentPane().setLayout(new BorderLayout());
        initFileTable();
        initTreatPanel();

        this.setVisible(true);
    }

    private void initFileTable() {
        fileTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(fileTable);

        String[] titles = new String[]{
                Application.getString("fileTreatFrame.table.col1"),
                Application.getString("fileTreatFrame.table.col2"),
                Application.getString("fileTreatFrame.table.col3")};
        DefaultTableModel tableModel = new DefaultTableModel(null, titles) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        fileTable.setModel(tableModel);
        fileTable.setColumnSelectionAllowed(false);
        fileTable.setDefaultRenderer(Object.class, new LabelTableCellRender());
        fileTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel columnModel = fileTable.getColumnModel();
        columnModel.getColumn(1).setPreferredWidth(230);
        fileTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    //双击事件
                    System.out.println(fileTable.getValueAt(fileTable.getSelectedRow(), 1));
                    selectFile(fileTable.getSelectedRow());
                }
            }
        });
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton addButton = new JButton(Application.getString("fileTreatFrame.add"));
        addButton.setActionCommand("添加文件");
        addButton.addActionListener(this);
        JButton deleteButton = new JButton(Application.getString("fileTreatFrame.delete"));
        deleteButton.setActionCommand("删除文件");
        deleteButton.addActionListener(this);
        JButton clearButton = new JButton(Application.getString("fileTreatFrame.clear"));
        clearButton.setActionCommand("清空列表");
        clearButton.addActionListener(this);
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel filePanel = new JPanel(new BorderLayout(5, 5));
        filePanel.add(scrollPane, BorderLayout.CENTER);
        filePanel.add(buttonPanel, BorderLayout.SOUTH);
        this.getContentPane().add(filePanel, BorderLayout.CENTER);
    }

    private void initTreatPanel() {
        MouseAdapter mouseAdapter = new TextFieldClickListener();

        JPanel renamePanel = new JPanel(new GridBagLayout());
        renamePanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("fileTreatFrame.rename.title")));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JLabel prefixLabel = new JLabel(
                Application.getString("fileTreatFrame.rename.label"), JLabel.LEFT);
        prefixLabel.setPreferredSize(new Dimension(180, 20));
        renamePanel.add(prefixLabel, constraints);
        prefixTextField = new JTextField();
        constraints.gridy = 1;
        renamePanel.add(prefixTextField, constraints);
        JLabel folderLabel = new JLabel(
                Application.getString("fileTreatFrame.rename.folder"), JLabel.LEFT);
        constraints.gridy = 2;
        renamePanel.add(folderLabel, constraints);
        targetFolderTextField = new JTextField();
        targetFolderTextField.setEditable(false);
        targetFolderTextField.addMouseListener(mouseAdapter);
        constraints.gridy = 3;
        renamePanel.add(targetFolderTextField, constraints);
        JButton renameButton = new JButton(Application.getString("fileTreatFrame.rename.button"));
        renameButton.setActionCommand("重命名");
        renameButton.addActionListener(this);
        constraints.gridy = 4;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        renamePanel.add(renameButton, constraints);

        JPanel mergePanel = new JPanel(new GridBagLayout());
        mergePanel.setBorder(BorderFactory.createTitledBorder(
                Application.getString("fileTreatFrame.merge.title")));
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JLabel mergeLabel = new JLabel(
                Application.getString("fileTreatFrame.merge.label"), JLabel.LEFT);
        mergeLabel.setPreferredSize(new Dimension(180, 20));
        mergePanel.add(mergeLabel, constraints);
        filePathTextField = new JTextField();
        filePathTextField.setEditable(false);
        filePathTextField.addMouseListener(mouseAdapter);
        constraints.gridy = 1;
        mergePanel.add(filePathTextField, constraints);
        JButton mergeButton = new JButton(Application.getString("fileTreatFrame.merge.button"));
        mergeButton.setActionCommand("合并文件");
        mergeButton.addActionListener(this);
        constraints.gridy = 2;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        mergePanel.add(mergeButton, constraints);

        JPanel treatPanel = new JPanel(new GridLayout(2, 1, 3, 3));
        treatPanel.add(renamePanel);
        treatPanel.add(mergePanel);
        this.getContentPane().add(treatPanel, BorderLayout.EAST);
    }


    //通过文件选择器单选文件，并替换当前行的信息
    private void selectFile(int selectedRow) {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("fileTreatFrame.fileChooser.title1"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            DefaultTableModel tableModel = (DefaultTableModel) fileTable.getModel();
            String filePath = file.getPath();
            String fileSize = StringUtils.formatByte(file.length());
            tableModel.setValueAt(filePath, selectedRow, 1);
            tableModel.setValueAt(fileSize, selectedRow, 2);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "添加文件" -> addFiles();
            case "删除文件" -> deleteSelectFile();
            case "清空列表" -> clearFiles();
            case "重命名" -> rename();
            case "合并文件" -> merge();
        }
    }

    //选择文件夹
    private void selectedFolder() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("fileTreatFrame.fileChooser.title2"));
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File folder = fileChooser.getSelectedFile();
            targetFolderTextField.setText(folder.getPath());
            targetFolderTextField.setToolTipText(folder.getPath());
        }
    }

    //合并文件
    private void merge() {
        if (fileTable.getRowCount() <= 0) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error1"));
            return;
        }
        String targetFilePath = filePathTextField.getText().trim();
        if (StringUtils.isEmpty(targetFilePath)) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error2"));
            return;
        }
        List<String> files = new ArrayList<>();
        for (int i = 0; i < fileTable.getRowCount(); i++) {
            String filePath = fileTable.getValueAt(i, 1).toString();
            if (!new File(filePath).exists()) {
                JOptionPane.showMessageDialog(this,
                        filePath + Application.getString("fileTreatFrame.dialog.error3"));
                return;
            }
            files.add(filePath);
        }
        isBusy = true;
        boolean result = FileUtils.mergeFiles(files, targetFilePath);
        isBusy = false;
        if (result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.success1"));
        } else {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error4"));
        }
    }

    //重命名文件
    private void rename() {
        if (fileTable.getRowCount() <= 0) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error5"));
            return;
        }
        String prefix = prefixTextField.getText().trim();
        if (StringUtils.isEmpty(prefix)) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error6"));
            return;
        }
        String folderPath = targetFolderTextField.getText().trim();
        if (StringUtils.isEmpty(folderPath)) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error7"));
            return;
        }
        List<String> files = new ArrayList<>();
        for (int i = 0; i < fileTable.getRowCount(); i++) {
            String filePath = fileTable.getValueAt(i, 1).toString();
            if (!new File(filePath).exists()) {
                JOptionPane.showMessageDialog(this,
                        filePath + Application.getString("fileTreatFrame.dialog.error8"));
                return;
            }
            files.add(filePath);
        }
        isBusy = true;
        boolean result = FileUtils.renameFiles(files, folderPath, prefix);
        isBusy = false;
        if (result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.success2"));
        } else {
            JOptionPane.showMessageDialog(this,
                    Application.getString("fileTreatFrame.dialog.error9"));
        }
    }

    //指定要保存的合并后的文件
    private void saveMergeFile() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle( Application.getString("fileTreatFrame.fileChooser.title3"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(false);
        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File newFile = fileChooser.getSelectedFile();
            filePathTextField.setText(newFile.getPath());
            filePathTextField.setToolTipText(newFile.getPath());
        }
    }

    //清空文件列表
    private void clearFiles() {
        if (fileTable.getRowCount() == 0) {
            return;
        }
        DefaultTableModel tableModel = (DefaultTableModel) fileTable.getModel();
        int rowCount = fileTable.getRowCount();
        for (int i = rowCount - 1; i >= 0; i--) {
            tableModel.removeRow(i);
        }
    }

    //删除选中的文件行
    private void deleteSelectFile() {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        DefaultTableModel tableModel = (DefaultTableModel) fileTable.getModel();
        tableModel.removeRow(selectedRow);
    }

    private void addFiles() {
        JFileChooser fileChooser = Application.fileChooser;
        fileChooser.setDialogTitle(Application.getString("fileTreatFrame.fileChooser.title1"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setMultiSelectionEnabled(true);
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            DefaultTableModel tableModel = (DefaultTableModel) fileTable.getModel();
            for (File file : files) {
                int id = fileTable.getRowCount() + 1;
                String filePath = file.getPath();
                String fileSize = StringUtils.formatByte(file.length());
                tableModel.addRow(new Object[]{id, filePath, fileSize});
            }
        }
    }

    private class TextFieldClickListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getButton() == MouseEvent.BUTTON1) {
                //左键单击
                if (e.getSource() == targetFolderTextField) {
                    selectedFolder();
                } else if (e.getSource() == filePathTextField) {
                    saveMergeFile();
                }
            }
        }
    }

    public static void main(String[] args) {
        ZyyBioTheme.setup();
        new FileTreatFrame();
    }
}
