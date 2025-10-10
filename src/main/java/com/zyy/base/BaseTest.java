package com.zyy.base;

import org.biojava.nbio.core.sequence.DNASequence;

import java.io.File;

public class BaseTest {
    public static void main(String[] args) {
        File file = new File("E:\\诺安百特工作\\数据\\噬菌体序列\\分析\\annotation\\gbk\\ASP11.fasta.genbank");
        DNASequence sequence = SeqIOTools.getDNASequence(file, SeqFormat.GENBANK);
        System.out.println("GC含量：" + SequenceTools.getGCContent(sequence));
        System.out.println("序列长度：" + SequenceTools.getSeqLength(sequence));
        System.out.println("基因数量：" + SequenceTools.getGeneCount(sequence));
        System.out.println("正链数量：" + SequenceTools.getPositiveGeneCount(sequence));
        System.out.println("负链数量：" + SequenceTools.getNegativeGeneCount(sequence));
        System.out.println("总的基因数量：" + SequenceTools.getGenesBySequence(sequence).size());

    }
}
