package com.zyy.view.renderer;

import com.zyy.utils.Application;
import com.zyy.view.ResultFileSetPanel;

import javax.swing.JLabel;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.Component;

/**
 * 分析结果集{@link ResultFileSetPanel}的各项列表的渲染器
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/5
 */
public class ResultSetTreeRenderer extends DefaultTreeCellRenderer {
    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel,
                                                  boolean expanded, boolean leaf,
                                                  int row, boolean hasFocus) {
        JLabel label = (JLabel) super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
        if (value instanceof DefaultMutableTreeNode treeNode) {
            if (treeNode.getUserObject() instanceof ResultFileSetPanel.NodeInfo nodeInfo) {
                String labelText = nodeInfo.getLabel();
                if ("resultPanel.prompt".equals(labelText)) {
                    label.setText(Application.getString("resultPanel.prompt"));
                } else if("resultPanel.addResult.unnamed".equals(labelText)){
                    label.setText(Application.getString("resultPanel.addResult.unnamed"));
                }else{
                    label.setText(labelText);
                }
                if (leaf && nodeInfo.getInfo() != null) {
                    if (!nodeInfo.isExist()) {
                        //如果节点代表的文件不存在
                        label.setForeground(Theme.errorColor);
                        label.setToolTipText(nodeInfo.getInfo() +
                                Application.getString("resultTree.prompt1"));
                    } else if (!nodeInfo.isHasContent()) {
                        //如果节点代表的文件存在，但是没有内容数据
                        label.setForeground(Theme.warnningColor);
                        label.setToolTipText(nodeInfo.getInfo() +
                                Application.getString("resultTree.prompt2"));
                    } else {
                        label.setToolTipText(nodeInfo.getInfo());
                    }
                    if (nodeInfo.getIcon() != null) {
                        label.setIcon(nodeInfo.getIcon());
                    }
                } else {
                    label.setToolTipText(nodeInfo.getLabel());
                }
            }
        }
        return label;
    }
}
