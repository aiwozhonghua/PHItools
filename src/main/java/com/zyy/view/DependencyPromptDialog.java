package com.zyy.view;

import com.zyy.flow.Dependency;
import com.zyy.utils.Application;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.Theme;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.List;
import java.util.Map;

/**
 * 提示依赖信息的对话框
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/16 11:33
 */
public class DependencyPromptDialog extends JDialog {

    private DependencyPromptDialog(Window owner, Map<String, List<Dependency>> dependencyMap) {
        super(owner);
        this.setAlwaysOnTop(true);
        this.setTitle(Application.getString("dependencyDialog.title"));
        this.setModalityType(ModalityType.APPLICATION_MODAL);

        if (dependencyMap == null) {
            this.getContentPane().add(new JLabel(Application.getString("dependencyDialog.label.empty")));
        } else {
            this.setMinimumSize(new Dimension(50, 50));
            this.setMaximumSize(new Dimension(400, 600));
            JPanel panel = new JPanel();
            JScrollPane scrollPane = new JScrollPane(panel);
            this.getContentPane().add(scrollPane, BorderLayout.CENTER);
            initUI(panel, dependencyMap);
        }
        this.pack();
    }

    //初始化要展示的依赖信息
    private void initUI(JPanel panel, Map<String, List<Dependency>> dependencyMap) {
        panel.setLayout(new GridBagLayout());

        List<Dependency> warningList = dependencyMap.get("warning");
        List<Dependency> errorList = dependencyMap.get("error");
        int row = 0;
        if (warningList != null && !warningList.isEmpty()) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = row;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.BOTH;
            constraints.insets = new Insets(2, 2, 2, 2);
            JLabel warningLabel = new JLabel(Application.getString("warn"), JLabel.LEFT);
            warningLabel.setForeground(Theme.warnningColor);
            panel.add(warningLabel, constraints);
            row++;
            for (Dependency dependency : warningList) {
                JLabel label = new JLabel(
                        dependency.getName() +
                                Application.getString("dependencyDialog.label.version1") +
                                dependency.getVersion() +
                                Application.getString("dependencyDialog.label.version2"), JLabel.LEFT);
                label.setForeground(Theme.warnningColor);
                label.setToolTipText(StringUtils.isEmpty(dependency.getDescription()) ? null : dependency.getDescription());
                constraints = new GridBagConstraints();
                constraints.gridx = 0;
                constraints.gridy = row;
                constraints.weightx = 1;
                constraints.fill = GridBagConstraints.BOTH;
                constraints.insets = new Insets(2, 2, 2, 2);
                panel.add(label, constraints);
                row++;
            }
        }
        if (errorList != null && !errorList.isEmpty()) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = row;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.BOTH;
            constraints.insets = new Insets(2, 2, 2, 2);
            JLabel errorLabel = new JLabel(Application.getString("error"), JLabel.LEFT);
            errorLabel.setForeground(Theme.errorColor);
            panel.add(errorLabel, constraints);
            row++;
            for (Dependency dependency : errorList) {
                JLabel label = new JLabel(
                        dependency.getName() + "(" + dependency.getVersion() +
                                Application.getString("dependencyDialog.label.errorInfo"), JLabel.LEFT);
                label.setForeground(Theme.errorColor);
                label.setToolTipText(StringUtils.isEmpty(dependency.getDescription()) ? null : dependency.getDescription());
                constraints = new GridBagConstraints();
                constraints.gridx = 0;
                constraints.gridy = row;
                constraints.weightx = 1;
                constraints.fill = GridBagConstraints.BOTH;
                constraints.insets = new Insets(2, 2, 2, 2);
                panel.add(label, constraints);
                row++;
            }
        }
    }

    /**
     * 展示信息提示对话框
     *
     * @param window        {@link Window}
     * @param dependencyMap Map<String, List<Dependency>>
     */
    public static void showDialog(Window window, Map<String, List<Dependency>> dependencyMap) {
        DependencyPromptDialog dialog = new DependencyPromptDialog(window, dependencyMap);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }
}
