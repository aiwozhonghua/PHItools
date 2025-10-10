package com.zyy.base;

import org.biojava.nbio.core.sequence.compound.NucleotideCompound;
import org.biojava.nbio.core.sequence.template.AbstractSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * 基因组信息，可以是RNA、DNA等信息
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public class Genome {
    private AbstractSequence<NucleotideCompound> sequence = null;
    private List<Gene> geneList = new ArrayList<>();

    /**
     * 无参构造方法
     */
    public Genome() {
    }

    /**
     * 根据提供的核酸序列对象创建基因组对象
     * @param sequence {@link AbstractSequence}
     */
    public Genome(AbstractSequence<NucleotideCompound> sequence) {
        setSequence(sequence);
    }

    /**
     * 根据指定的sequence对象设置基因组相关信息
     * @param sequence {@link AbstractSequence}
     */
    public void setSequence(AbstractSequence<NucleotideCompound> sequence) {
        if (sequence != null) {
            this.sequence = sequence;
        }
        this.geneList.addAll(SequenceTools.getGenesBySequence(this.sequence));
    }

    public float getGCContent() {
        return SequenceTools.getGCContent(this.sequence);
    }

    public List<Gene> getGeneList() {
        return geneList;
    }

    public void setGeneList(List<Gene> geneList) {
        this.geneList = geneList;
    }
}
