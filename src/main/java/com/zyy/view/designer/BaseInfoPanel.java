package com.zyy.view.designer;

import com.zyy.flow.ModuleInfo;
import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import org.jdom2.Element;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 模块设计器面板中的模块参数信息面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 15:05
 */
public class BaseInfoPanel extends JPanel {

    //    <moduleName>-->
//    <!--        <type></type>-->
//    <!--        <path></path>-->
//    <!--        <version></version>-->
//    <!--        <cite></cite>-->
//    <!--        <description></description>-->
//    <!--    </moduleName>-->

    private final JTextField nameField;
    private final JTextField modulePathField;
    private final JComboBox<String> typeBox;
    private final JTextField versionField;
    private final JTextField citeField;
    private final JTextField descriptionField;

    private final String[] typeKeys;

    /**
     * 构造方法，创建此类实例对象
     */
    public BaseInfoPanel() {
        nameField = new JTextField();
        modulePathField = new JTextField();
        //根据中英文，获取指定语言的文本
        typeKeys = ModuleInfo.ModuleType.getModuleTypes();
        String[] types = new String[typeKeys.length];
        for (int i = 0; i < typeKeys.length; i++) {
            types[i] = Application.getString(typeKeys[i]);
        }
        typeBox = new JComboBox<>(types);
        versionField = new JTextField();
        citeField = new JTextField();
        descriptionField = new JTextField();

        //初始化相关组件
        typeBox.setSelectedIndex(0);

        JLabel nameLabel = new JLabel(Application.getString("baseInfoPanel.name"), JLabel.RIGHT);
        JLabel modulePathLabel = new JLabel(Application.getString("baseInfoPanel.path"), JLabel.RIGHT);
        JLabel typeLabel = new JLabel(Application.getString("baseInfoPanel.type"), JLabel.RIGHT);
        JLabel versionLabel = new JLabel(Application.getString("baseInfoPanel.version"), JLabel.RIGHT);
        JLabel citeLabel = new JLabel(Application.getString("baseInfoPanel.cite"), JLabel.RIGHT);
        JLabel descriptionLabel = new JLabel(Application.getString("baseInfoPanel.desc"), JLabel.RIGHT);

        nameLabel.setToolTipText(Application.getString("baseInfoPanel.nameTip"));
        modulePathLabel.setToolTipText(Application.getString("baseInfoPanel.pathTip"));
        typeLabel.setToolTipText(Application.getString("baseInfoPanel.typeTip"));
        versionLabel.setToolTipText(Application.getString("baseInfoPanel.versionTip"));
        citeLabel.setToolTipText(Application.getString("baseInfoPanel.citeTip"));
        descriptionLabel.setToolTipText(Application.getString("baseInfoPanel.descTip"));

        this.setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 0;
        this.add(nameLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(nameField, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 1;
        this.add(modulePathLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(modulePathField, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 2;
        this.add(typeLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 2;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(typeBox, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 3;
        this.add(versionLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 3;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(versionField, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 4;
        this.add(citeLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 4;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(citeField, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 0;
        constraints.gridy = 5;
        this.add(descriptionLabel, constraints);

        constraints = new GridBagConstraints();
        constraints.insets = new Insets(3, 5, 3, 5);
        constraints.gridx = 1;
        constraints.gridy = 5;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        this.add(descriptionField, constraints);
    }

    /**
     * 检查各项参数是否不符合要求
     *
     * @return boolean
     */
    public boolean invalidParameters() {
        String name = nameField.getText().trim();
        String path = modulePathField.getText().trim();
        int typeIndex = typeBox.getSelectedIndex();
        if (StringUtils.isEmpty(name)) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("baseInfoPanel.error1"));
            return true;
        }
        if (!FileUtils.existFile(path)) {
            int option = JOptionPane.showConfirmDialog(this,
                    Application.getString("baseInfoPanel.error2"));
            if (option == JOptionPane.NO_OPTION) {
                return true;
            }
        }
        if (typeIndex == -1) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("baseInfoPanel.error3"));
            return true;
        }
        return false;
    }

    /**
     * 向指定的父节点中加入元素
     *
     * @param parentElement {@link Element}
     */
    public void createModuleInfoElement(Element parentElement) {
        String path = modulePathField.getText().trim();
        String type = typeKeys[typeBox.getSelectedIndex()];
        String version = versionField.getText().trim();
        String cite = citeField.getText().trim();
        String description = descriptionField.getText().trim();

        Element typeElement = new Element("type");
        Element pathElement = new Element("path");
        Element versionElement = new Element("version");
        Element citeElement = new Element("cite");
        Element descriptionElement = new Element("description");

        typeElement.setText(type);
        pathElement.setText(path);
        versionElement.setText(version);
        citeElement.setText(cite);
        descriptionElement.setText(description);

        parentElement.addContent(typeElement);
        parentElement.addContent(pathElement);
        parentElement.addContent(versionElement);
        parentElement.addContent(citeElement);
        parentElement.addContent(descriptionElement);
    }

    /**
     * 获取用户输入的模块名称
     *
     * @return String
     */
    public String getModuleName() {
        return nameField.getText().trim();
    }

    /**
     * 清空参数信息
     */
    public void clearInfos() {
        nameField.setText("");
        modulePathField.setText("");
        typeBox.setSelectedIndex(0);
        versionField.setText("");
        citeField.setText("");
        descriptionField.setText("");
    }

    /**
     * 根据ModuleInfo对象给面板设置参数信息
     *
     * @param moduleInfo {@link ModuleInfo}
     */
    public void setModuleInfo(ModuleInfo moduleInfo) {
        if (moduleInfo == null) {
            return;
        }
        int typeIndex = 0;
        String type = moduleInfo.getType().getName();
        for (int i = 0; i < typeKeys.length; i++) {
            String srcType = typeKeys[i];
            if (srcType.equals(type)) {
                typeIndex = i;
                break;
            }
        }

        nameField.setText(moduleInfo.getName());
        modulePathField.setText(moduleInfo.getPath());
        typeBox.setSelectedIndex(typeIndex);
        versionField.setText(moduleInfo.getVersion());
        citeField.setText(moduleInfo.getCite());
        descriptionField.setText(moduleInfo.getDescription());
    }
}
