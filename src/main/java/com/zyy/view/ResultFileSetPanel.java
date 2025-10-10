package com.zyy.view;


import com.zyy.utils.Application;
import com.zyy.utils.FileUtils;
import com.zyy.utils.StringUtils;
import com.zyy.view.renderer.ResultSetTreeRenderer;

import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeSelectionModel;
import javax.swing.tree.TreePath;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * 用于展示分析后输出结果文件的列表面板
 * @author 赵远洋
 * @version 1.0
 * @date 2024/11/5
 */
public class ResultFileSetPanel extends JPanel {
    private final JTree resultTree;

    private final DefaultTreeModel treeModel;
    private final DefaultMutableTreeNode rootNode;

    private final JPopupMenu popupMenu;
    private final ActionMenuItem selectAllItem;
    private final ActionMenuItem copySelectedPath;
    private final ActionMenuItem exportSelectedFiles;
    private final ActionMenuItem collapseItem;
    private final ActionMenuItem expandItem;
    private final ActionMenuItem openFileItem;

    /**
     * 构造方法，创建此类实例对象
     */
    public ResultFileSetPanel(){
        resultTree = new JTree();
        JScrollPane scrollPane = new JScrollPane(resultTree);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(15);

        resultTree.setEditable(false);
        resultTree.setOpaque(false);
        resultTree.setBorder(new EmptyBorder(5,5,5,5));
        resultTree.setSelectionModel(new DefaultTreeSelectionModel());
        resultTree.setCellRenderer(new ResultSetTreeRenderer());
        resultTree.setAutoscrolls(true);
        resultTree.setToolTipText(Application.getString("resultPanel.prompt"));

        NodeInfo rootNodeInfo = new NodeInfo(null,
                "resultPanel.prompt",
                false, false, null);
        rootNode = new DefaultMutableTreeNode(rootNodeInfo);
        treeModel = new DefaultTreeModel(rootNode);
        resultTree.setModel(treeModel);

        this.setLayout(new BorderLayout());
        this.add(scrollPane, BorderLayout.CENTER);

        popupMenu = new JPopupMenu();
        ItemActionListener actionListener = new ItemActionListener();
        selectAllItem = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.selectedAll"),
                "全选", actionListener);
        popupMenu.add(selectAllItem);
        copySelectedPath = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.copyPath"),
                "复制选中文件路径", actionListener);
        popupMenu.add(copySelectedPath);
        exportSelectedFiles = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.exportFile"),
                "导出选中文件", actionListener);
        popupMenu.add(exportSelectedFiles);
        collapseItem = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.collapse"),
                "全部折叠", actionListener);
        popupMenu.add(collapseItem);
        expandItem = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.expand"),
                "全部展开", actionListener);
        popupMenu.add(expandItem);
        openFileItem = new ActionMenuItem(
                Application.getString("resultPanel.popupMenu.open"),
                "打开文件", actionListener);
        popupMenu.add(openFileItem);
        resultTree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    popupMenu.show(resultTree, e.getX(), e.getY());
                }
            }
        });
    }

    /**
     * 将结果列表中的内容清空
     */
    public void clearResultList(){
        rootNode.removeAllChildren();
    }

    /**
     * 向指定的节点中导入文件路径列表
     * @param tarName 要分析的目标对象名称
     * @param files {@link List<String>}
     */
    public void addResultList(String tarName, List<String> files){
        if (StringUtils.isEmpty(tarName)) {
            tarName = "resultPanel.addResult.unnamed";
        }
        DefaultMutableTreeNode node = addNode(rootNode, tarName);
        if (files == null) {
            return;
        }
        for (String path : files) {
            addLeaf(node, path);
        }
        treeModel.reload();

        TreePath treePath = new TreePath(node.getPath());
        resultTree.makeVisible(treePath);
        resultTree.expandPath(treePath);
    }

    //添加节点
    private DefaultMutableTreeNode addNode(DefaultMutableTreeNode parentNode, String name) {
        NodeInfo nodeInfo = new NodeInfo(null, name, false, false, null);
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(nodeInfo);
        parentNode.add(node);
        return node;
    }

    //添加叶子
    private void addLeaf(DefaultMutableTreeNode parentNode, String filepath) {
        //需要判断该路径所代表的文件是否存在，是否有内容以及后缀名类型
        if (filepath == null) {
            return;
        }
        NodeInfo nodeInfo = new NodeInfo(filepath, FileUtils.getFileName(filepath),
                FileUtils.existFile(filepath), FileUtils.getFileSize(filepath) > 0,
                StringUtils.getType(filepath));
        DefaultMutableTreeNode leaf = new DefaultMutableTreeNode(nodeInfo, false);
        parentNode.add(leaf);
    }

    /**
     * 获取所有选中的列表项，返回文件路径集合
     * @return List<String>
     */
    private List<String> getSelectedFiles(){
        List<String> selectedFilePaths = new ArrayList<>();
        TreePath[] treePaths = resultTree.getSelectionPaths();
        if (treePaths == null) {
            return selectedFilePaths;
        }
        for (TreePath treePath : treePaths) {
            if (treePath.getLastPathComponent() instanceof DefaultMutableTreeNode treeNode && treeNode.isLeaf()) {
                if (treeNode.getUserObject() instanceof NodeInfo nodeInfo && nodeInfo.isExist()) {
                        selectedFilePaths.add(nodeInfo.getInfo());
                }
            }
        }
        return selectedFilePaths;
    }

    /**
     * 展开所有节点
     */
    private void expandAll(JTree tree, DefaultMutableTreeNode treeNode) {
        for (int i = 0; i < treeNode.getChildCount(); i++) {
            DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) treeNode.getChildAt(i);
            TreePath treePath = new TreePath(childNode.getPath());
            expandAll(tree, childNode);
            tree.expandPath(treePath);
        }
    }

    /**
     * 导出选中的文件到目标文件夹中
     * @param selectedFilePaths List<String>>
     */
    private void exportSelectedFiles(List<String> selectedFilePaths) {
        if (selectedFilePaths == null || selectedFilePaths.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    Application.getString("resultPanel.exportDialog.message"),
                    Application.getString("resultPanel.exportDialog.title"),
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(Application.getString("resultPanel.export.title"));
        fileChooser.setDialogType(JFileChooser.OPEN_DIALOG);
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            FileUtils.copyFilesToTargetDir(selectedFilePaths, fileChooser.getSelectedFile());
        }
    }

    /**
     * 将选中的文件路径复制到粘贴板中
     * @param selectedFilePaths List<String>>
     */
    private void copySelectedFilePaths(List<String> selectedFilePaths) {
        if (selectedFilePaths == null || selectedFilePaths.isEmpty()) {
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (String path : selectedFilePaths) {
            builder.append(path);
            builder.append("\n\r");
        }
        StringUtils.copySelectedText(builder.toString());
    }

    //打开选中的文件
    private void openFileBySystem(List<String> selectedFilePaths) {
        if (selectedFilePaths == null || selectedFilePaths.isEmpty()) {
            return;
        }
        String path = selectedFilePaths.getFirst();
        Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
        if (desktop != null) {
            try {
                desktop.open(new File(path));
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        Application.getString("resultPanel.open.error") + path);
            }
        }
    }

    /**
     * 更新UI界面的语言文本
     */
    public void updateUILanguage() {
        resultTree.setToolTipText(Application.getString("resultPanel.prompt"));

        selectAllItem.setText(Application.getString("resultPanel.popupMenu.selectedAll"));
        copySelectedPath.setText(Application.getString("resultPanel.popupMenu.copyPath"));
        exportSelectedFiles.setText(Application.getString("resultPanel.popupMenu.exportFile"));
        collapseItem.setText(Application.getString("resultPanel.popupMenu.collapse"));
        expandItem.setText(Application.getString("resultPanel.popupMenu.expand"));
        openFileItem.setText(Application.getString("resultPanel.popupMenu.open"));
    }

    /**
     * 弹出的各项子菜单的事件监听器
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/5
     */
    private class ItemActionListener implements ActionListener{

        @Override
        public void actionPerformed(ActionEvent e) {
            //获取所有选中的节点
            List<String> selectedFilePaths = getSelectedFiles();
            switch (e.getActionCommand()) {
                case "全选" -> resultTree.setSelectionInterval(0, resultTree.getRowCount());
                case "复制选中文件路径" -> copySelectedFilePaths(selectedFilePaths);
                case "导出选中文件" -> exportSelectedFiles(selectedFilePaths);
                case "全部折叠" -> resultTree.collapsePath(new TreePath(rootNode));
                case "全部展开" -> expandAll(resultTree, rootNode);
                case "打开文件" -> openFileBySystem(selectedFilePaths);
            }
        }
    }
    /**
     * 用于封装特定节点信息的类
     * @author 赵远洋
     * @version 1.0
     * @date 2024/11/5
     */
    public static class NodeInfo{
        private final String info;
        private final String label;
        private final boolean exist;
        private final boolean hasContent;
        private ImageIcon icon;

        public NodeInfo(String info, String label, boolean exist, boolean hasContent, String type) {
            this.info = info;
            this.label = label;
            this.exist = exist;
            this.hasContent  = hasContent;
            URL url = NodeInfo.class.getResource("/" + type + ".png");
            if (url != null) {
                this.icon = new ImageIcon(url);
            }
        }

        public String getInfo() {
            return info;
        }

        public boolean isExist() {
            return exist;
        }

        public String getLabel() {
            return label;
        }

        public boolean isHasContent() {
            return hasContent;
        }

        public ImageIcon getIcon() {
            return icon;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
