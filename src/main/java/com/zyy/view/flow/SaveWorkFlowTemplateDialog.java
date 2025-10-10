package com.zyy.view.flow;

import com.zyy.flow.ModuleCollection;
import com.zyy.flow.Parameter;
import com.zyy.flow.WorkflowTemplate;
import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import com.zyy.view.module.ArrowTemplate;
import com.zyy.view.module.ModuleTemplate;
import org.jdom2.Document;
import org.jdom2.Element;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

/**
 * 保存工作流模板的对话框
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/17 8:56
 */
public class SaveWorkFlowTemplateDialog extends JDialog implements ActionListener {

    private final WorkflowTemplate template;
    private final JTextField nameField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JButton submitButton;
    private final JButton cancelButton;

    /**
     * 私有构造方法，创建一个对话框
     *
     * @param window   {@link Window}
     * @param template {@link WorkflowTemplate}
     */
    private SaveWorkFlowTemplateDialog(Window window, WorkflowTemplate template) {
        super(window);
        this.template = template;
        this.setTitle( Application.getString("saveFlowTempDialog.title"));
        this.setModalityType(ModalityType.APPLICATION_MODAL);
        this.setSize(300, 200);
        this.setResizable(false);
        this.setLocationRelativeTo(null);

        submitButton = new JButton( Application.getString("saveFlowTempDialog.save"));
        cancelButton = new JButton( Application.getString("saveFlowTempDialog.cancel"));

        initUI();

        addListener();

    }

    //保存工作流
    private void saveWorkFlow() {
        //检查各项是否填写
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        if (StringUtils.isEmpty(name)) {
            JOptionPane.showMessageDialog(this, "工作流模板名称不能为空");
            return;
        }
        if (StringUtils.isEmpty(description)) {
            JOptionPane.showMessageDialog(this, "工作流模板描述不能为空");
            return;
        }
        //给对象设置参数信息
        this.template.setName(name);
        this.template.setDescription(description);
        boolean result = writeWorkFlowInfoToXml(template);
        if (result) {
            JOptionPane.showMessageDialog(this, "工作流模板保存成功，重启应用即可刷新工作流模块列表");
            dispose();
        }
    }

    //将工作流模板对象写入到xml文件中，并将文件保存到用户配置目录下
    private boolean writeWorkFlowInfoToXml(WorkflowTemplate template) {
        if (template == null) {
            return false;
        }
        Document document = new Document();
        Element rootElement = new Element("workflow");
        document.setRootElement(rootElement);

        //保存名称和描述信息
        Element nameElement = new Element("name");
        nameElement.setText(template.getName());
        rootElement.addContent(nameElement);
        Element descriptionElement = new Element("description");
        descriptionElement.setText(template.getDescription());
        rootElement.addContent(descriptionElement);

        //保存所有的模块名称信息，并按照层次排列
        Element modulesElement = new Element("modules");
        rootElement.addContent(modulesElement);
        for (ModuleTemplate module : template.getModuleTemplateList()) {
            Element moduleElement = new Element("module");
            modulesElement.addContent(moduleElement);

            Element moduleNameElement = new Element("name");
            Element xElement = new Element("x");
            Element yElement = new Element("y");
            Element indexElement = new Element("index");
            moduleElement.addContent(moduleNameElement);
            moduleElement.addContent(xElement);
            moduleElement.addContent(yElement);
            moduleElement.addContent(indexElement);

            moduleNameElement.setText(module.getModuleName());
            xElement.setText(String.valueOf(module.getX()));
            yElement.setText(String.valueOf(module.getY()));
            indexElement.setText(String.valueOf(module.getIndex()));

            //再将各项参数也保存
            Element parametersElement = new Element("parameters");
            moduleElement.addContent(parametersElement);
            for (Parameter parameter : module.getParameterList()) {
                Element parameterElement = new Element("parameter");
                parametersElement.addContent(parameterElement);

                Element keyElement = new Element("key");
                Element flagElement = new Element("flag");
                Element defaultElement = new Element("defaultValue");
                Element selectedValuesElement = new Element("selectedValues");
                Element descElement = new Element("description");
                Element selectedElement = new Element("selected");

                keyElement.setText(parameter.getKey());
                flagElement.setText(String.valueOf(parameter.isFlag()));
                defaultElement.setText(parameter.getDefaultValue());
                selectedValuesElement.setText(StringUtils.mergeStringArray(parameter.getSelectedValues(), ","));
                descElement.setText(parameter.getDescription());
                selectedElement.setText(String.valueOf(parameter.isSelected()));

                parameterElement.addContent(keyElement);
                parameterElement.addContent(defaultElement);
                parameterElement.addContent(descElement);
                parameterElement.addContent(flagElement);
                parameterElement.addContent(selectedValuesElement);
                parameterElement.addContent(selectedElement);
            }
        }

        //保存所有的模块之间的连接器信息
        Element linkersElement = new Element("linkers");
        rootElement.addContent(linkersElement);
        for (ArrowTemplate linker : template.getArrowTemplateList()) {
            Element linkerElement = new Element("linker");
            linkersElement.addContent(linkerElement);

            Element startModuleElement = new Element("startModuleIndex");
            Element startIndexElement = new Element("startIndex");
            Element endModuleElement = new Element("endModuleIndex");
            Element endIndexElement = new Element("endIndex");
            linkerElement.addContent(startModuleElement);
            linkerElement.addContent(startIndexElement);
            linkerElement.addContent(endModuleElement);
            linkerElement.addContent(endIndexElement);

            startModuleElement.setText(String.valueOf(linker.getStartModuleIndex()));
            startIndexElement.setText(String.valueOf(linker.getStartIndex()));
            endModuleElement.setText(String.valueOf(linker.getEndModuleIndex()));
            endIndexElement.setText(String.valueOf(linker.getEndIndex()));
        }

        //在用户配置目录下新建一个工作流模板文件
        String filePath = Application.userWorkflowPath + File.separator + template.getName() + ".xml";
        if (FileUtils.existFile(filePath) || ModuleCollection.templateMap.containsKey(template.getName())) {
            JOptionPane.showMessageDialog(this,
                    template.getName() +
                            Application.getString("saveFlowTempDialog.error1"));
            return false;
        }
        boolean result = FileUtils.writeXmlFile(document, new File(filePath));
        if (!result) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("saveFlowTempDialog.error2"));
            return false;
        }
        return true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "保存" -> saveWorkFlow();
            case "取消" -> dispose();
        }
    }

    //添加按钮的事件监听器
    private void addListener() {
        submitButton.addActionListener(this);
        cancelButton.addActionListener(this);
    }

    //初始化界面
    private void initUI() {
        this.getContentPane().setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(
                new JLabel( Application.getString("saveFlowTempDialog.nameLabel"), JLabel.LEFT), constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(nameField, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(
                new JLabel( Application.getString("saveFlowTempDialog.descLabel"), JLabel.LEFT), constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(descriptionField, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(submitButton, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 2;
        constraints.insets = new Insets(8, 8, 8, 8);
        this.getContentPane().add(cancelButton, constraints);
    }

    /**
     * 显示保存工作流模板的对话框
     *
     * @param window   {@link Window}
     * @param template {@link WorkflowTemplate}
     */
    public static void showDialog(Window window, WorkflowTemplate template) {
        if (template == null) {
            JOptionPane.showMessageDialog(window,
                    Application.getString("saveFlowTempDialog.error3"));
            return;
        }
        SaveWorkFlowTemplateDialog dialog = new SaveWorkFlowTemplateDialog(window, template);
        dialog.setVisible(true);
    }
}
