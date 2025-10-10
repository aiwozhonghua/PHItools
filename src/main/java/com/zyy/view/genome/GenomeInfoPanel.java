package com.zyy.view.genome;

import com.zyy.utils.Application;
import com.zyy.view.renderer.ThemeLeftFixedSplitPanel;
import org.biojava.nbio.core.sequence.DNASequence;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.util.LinkedHashMap;

/**
 * 基因组的信息面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2025/4/13 16:17
 */
public class GenomeInfoPanel extends JPanel {

    private LinkedHashMap<String, DNASequence> genome;

    private final JList<String> contigList;
    private final JLabel listLabel;
    private final ContigInfoPanel contigInfoPanel;

    /**
     * 构造方法，创建此类实例对象
     */
    public GenomeInfoPanel() {
        this.contigInfoPanel = new ContigInfoPanel();
        this.contigList = new JList<>();
        this.contigList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.contigList.setDragEnabled(false);
        listLabel = new JLabel(Application.getString("genomeInfoPanel.list.empty"), JLabel.LEADING);
        listLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JScrollPane scrollPane = new JScrollPane(this.contigList);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(15);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.setLayout(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(listLabel, BorderLayout.SOUTH);

        ThemeLeftFixedSplitPanel splitPanel = new ThemeLeftFixedSplitPanel();
        splitPanel.setDividerLocation(0.25f);
        splitPanel.setLeftComponent(panel);
        splitPanel.setRightComponent(contigInfoPanel);

        this.setLayout(new BorderLayout());
        this.add(splitPanel);

        //add listener
        this.contigList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String name = contigList.getSelectedValue();
                DNASequence sequence = this.genome.getOrDefault(name, null);
                contigInfoPanel.setSequence(sequence);
            }
        });

        updateData();
    }

    /**
     * 设置基因组信息
     *
     * @param genome LinkedHashMap<String, DNASequence>
     */
    public void setGenome(LinkedHashMap<String, DNASequence> genome) {
        this.genome = genome;
        updateData();
    }

    //更新组件数据
    private void updateData() {
        this.contigList.setListData(new String[0]);
        this.contigInfoPanel.setSequence(null);
        this.listLabel.setText(Application.getString("genomeInfoPanel.list.empty"));
        if (this.genome != null && !this.genome.isEmpty()) {
            //获取genome的所有contig名称
            String[] names = genome.sequencedKeySet().toArray(new String[0]);
            this.listLabel.setText(Application.getString("genomeInfoPanel.list.prompt1") +
                    names.length +
                    Application.getString("genomeInfoPanel.list.prompt2"));
            if (names.length > 0) {
                this.contigList.setListData(names);
                this.contigList.setSelectedIndex(0);
            }
        }
    }

    /**
     * 更新ui界面的文本语言
     */
    public void updateUILanguage() {
        int count = this.contigList.getModel().getSize();
        if (count <= 0) {
            this.listLabel.setText(Application.getString("genomeInfoPanel.list.empty"));
        } else {
            this.listLabel.setText(Application.getString("genomeInfoPanel.list.prompt1") +
                    count +
                    Application.getString("genomeInfoPanel.list.prompt2"));
        }
        this.contigInfoPanel.updateUILanguage();
    }
}
