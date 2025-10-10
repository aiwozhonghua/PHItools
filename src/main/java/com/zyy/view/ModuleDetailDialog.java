package com.zyy.view;

import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * 模块的详细信息对话框
 * @version 1.0
 * @author 赵远洋
 * @date 2025/8/4 10:27
 */
public class ModuleDetailDialog extends JDialog {
    private final ModuleInfo moduleInfo;

    public ModuleDetailDialog(ModuleInfo moduleInfo) {
        this.moduleInfo = moduleInfo;

        this.setTitle(Application.getString("moduleDetailDialog.title"));
        this.setSize(400, 300);
        this.setLocationRelativeTo(null);
        this.setAlwaysOnTop(true);
        this.setModalityType(ModalityType.APPLICATION_MODAL);
        this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        initView();
    }

    //init dialog view
    private void initView() {
        JPanel panel = new JPanel();
        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(10);
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);
        this.getContentPane().add(scrollPane);

        panel.setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(5, 5, 5, 5);
        JLabel nameLabel = new JLabel(Application.getString("moduleDetailDialog.name"));
        panel.add(nameLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JTextField nameField = new JTextField(moduleInfo.getName());
        nameField.setEditable(false);
        nameField.setToolTipText(moduleInfo.getName());
        panel.add(nameField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        JLabel versionLabel = new JLabel(Application.getString("moduleDetailDialog.version"));
        panel.add(versionLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JTextField versionField = new JTextField(moduleInfo.getVersion());
        versionField.setEditable(false);
        versionField.setToolTipText(moduleInfo.getVersion());
        panel.add(versionField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 2;
        JLabel typeLabel = new JLabel(Application.getString("moduleDetailDialog.type"));
        panel.add(typeLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        String typeString = Application.getString(moduleInfo.getType().getName());
        JTextField typeField = new JTextField(typeString);
        typeField.setEditable(false);
        typeField.setToolTipText(typeString);
        panel.add(typeField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 3;
        JLabel descLabel = new JLabel(Application.getString("moduleDetailDialog.description"));
        panel.add(descLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JTextField descField = new JTextField(moduleInfo.getDescription());
        descField.setEditable(false);
        descField.setToolTipText(moduleInfo.getDescription());
        panel.add(descField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 4;
        JLabel citeLabel = new JLabel(Application.getString("moduleDetailDialog.cite"));
        panel.add(citeLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JTextField citeField = new JTextField(moduleInfo.getCite());
        citeField.setEditable(false);
        citeField.setToolTipText(moduleInfo.getCite());
        panel.add(citeField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 5;
        JLabel pathLabel = new JLabel(Application.getString("moduleDetailDialog.path"));
        panel.add(pathLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JTextField pathField = new JTextField(moduleInfo.getPath());
        pathField.setEditable(false);
        pathField.setToolTipText(moduleInfo.getPath());
        panel.add(pathField, constraints);
    }
}
