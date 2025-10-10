package com.zyy.view.genome;

import com.zyy.base.Gene;
import com.zyy.base.SequenceTools;
import org.biojava.nbio.core.sequence.DNASequence;

import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Contig或者染色体的信息面板
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/11 15:54
 */
public class ContigInfoPanel extends JPanel implements GeneSelectedListener{
    private final SequencePanel sequencePanel;
    private final GeneTablePanel geneTablePanel;
    private final SequencePanel geneSequencePanel;

    /**
     * 构造方法，创建此类实例对象
     */
    public ContigInfoPanel() {
        this.sequencePanel = new SequencePanel();
        this.geneTablePanel = new GeneTablePanel();
        this.geneSequencePanel = new SequencePanel();

        this.setLayout(new GridBagLayout());

        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.weighty = 1;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(sequencePanel, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.weighty = 0.8;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new Insets(5, 5, 5, 5);
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        this.add(geneTablePanel, gridBagConstraints);

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.weighty = 0.2;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.insets = new Insets(5, 5, 5, 5);
        this.add(geneSequencePanel, gridBagConstraints);

        //add listener
        this.geneTablePanel.addGeneSelectedListener(this);
    }

    /**
     * 设置DNA基因组序列信息
     * @param dnaSequence {@link DNASequence}
     */
    public void setSequence(DNASequence dnaSequence){
        this.sequencePanel.setSequence(null, true);
        this.geneTablePanel.setGeneData(null);
        this.geneSequencePanel.setSequence(null, false);
        if (dnaSequence == null) {
            return;
        }
        String sequence = dnaSequence.getSequenceAsString();
        List<Gene> geneList = SequenceTools.getGenesBySequence(dnaSequence);
        this.sequencePanel.setSequence(sequence, true);
        this.geneTablePanel.setGeneData(geneList);
    }

    /**
     * 更新界面语言文本
     */
    public void updateUILanguage() {
        sequencePanel.updateUILanguage();
        geneTablePanel.updateUILanguage();
        geneSequencePanel.updateUILanguage();
    }

    @Override
    public void selectedGene(Gene gene) {
        if (gene != null) {
            int start = Math.min(gene.getStart() - 1, gene.getEnd());
            int end = Math.max(gene.getStart() - 1, gene.getEnd());
            //设置基因组面板选中这个范围
            sequencePanel.selectText(start, end);
            //向氨基酸序列面板中添加序列
            geneSequencePanel.setSequence(gene.getProteinSequence(), false);
        }
    }
}
