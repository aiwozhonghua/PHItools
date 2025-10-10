package com.zyy.base;

import org.biojava.nbio.core.sequence.DNASequence;
import org.biojava.nbio.core.sequence.compound.DNACompoundSet;
import org.biojava.nbio.core.sequence.compound.NucleotideCompound;
import org.biojava.nbio.core.sequence.io.DNASequenceCreator;
import org.biojava.nbio.core.sequence.io.FastaReaderHelper;
import org.biojava.nbio.core.sequence.io.FastaWriterHelper;
import org.biojava.nbio.core.sequence.io.GenbankReader;
import org.biojava.nbio.core.sequence.io.GenbankReaderHelper;
import org.biojava.nbio.core.sequence.io.GenbankWriterHelper;
import org.biojava.nbio.core.sequence.io.GenericGenbankHeaderParser;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 用于操作生物信息序列文件的类，包括各种信息格式的文件的读写操作等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/28
 */
public class SeqIOTools {

    /**
     * 私有构造方法，不需要外部创建此类实例对象
     */
    private SeqIOTools() {

    }

    /**
     * 从指定类型的文件中得到DNA序列对象，默认读取文件中第一个序列对象
     *
     * @param file   File 指定格式的DNA信息文件
     * @param format {@link SeqFormat} 指定文件格式
     * @return DNASequence
     */
    public static DNASequence getDNASequence(File file, SeqFormat format) {
        LinkedHashMap<String, DNASequence> seqMap = getDNASeqMapByFile(file, format);
        if (seqMap == null || seqMap.isEmpty()) {
            return null;
        }
        return seqMap.sequencedValues().getFirst();
    }

    /**
     * 从指定类型的文件中得到DNA序列对象，默认读取文件中第一个序列对象
     *
     * @param file    File 指定格式的DNA信息文件
     * @param format  {@link SeqFormat} 指定文件格式
     * @param seqName 指定要获取的序列的名称
     * @return DNASequence
     */
    public static DNASequence getDNASequence(File file, SeqFormat format, String seqName) {
        LinkedHashMap<String, DNASequence> seqMap = getDNASeqMapByFile(file, format);
        if (seqMap == null || seqMap.isEmpty()) {
            return null;
        }
        return seqMap.get(seqName);
    }

    /**
     * 将DNA序列文件以指定的格式保存到指定的文件中，若文件存在，则覆盖。
     *
     * @param sequence {@link DNASequence}
     * @param format   {@link SeqFormat}
     * @return boolean 成功返回true，否则返回false
     */
    public static boolean saveDNASequence(DNASequence sequence, SeqFormat format, File file) {
        if (sequence == null) {
            return false;
        }
        List<DNASequence> seqList = new ArrayList<>();
        seqList.add(sequence);
        boolean result = true;
        try {
            switch (format) {
                case FASTA -> {
                    FastaWriterHelper.writeNucleotideSequence(file, seqList);
                }
                case GENBANK -> {
                    GenbankWriterHelper.writeSequence(file, sequence);
                }
            }
        } catch (Exception e) {
            //若写入出错，则返回false
            result = false;
            throw new RuntimeException(e);
        }
        return result;
    }

    /**
     * 从指定的文件和文件格式中获取该文件中所有的DNA序列
     *
     * @param file   File 指定格式的DNA信息文件
     * @param format {@link SeqFormat} 指定文件格式
     * @return LinkedHashMap<String, DNASequence>
     */
    public static LinkedHashMap<String, DNASequence> getDNASeqMapByFile(File file, SeqFormat format) {
        LinkedHashMap<String, DNASequence> seqMap = null;
        try {
            switch (format) {
                case FASTA -> {
                    seqMap = FastaReaderHelper.readFastaDNASequence(file);
                }
                case GENBANK -> {
                    FileInputStream inStream = new FileInputStream(file);
                    ZyyGenbankReader<DNASequence, NucleotideCompound> GenbankReader = new ZyyGenbankReader<>(
                            inStream,
                            new DNASequenceCreator(DNACompoundSet.getDNACompoundSet()));
                    seqMap = GenbankReader.process();
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return seqMap;
    }

}
