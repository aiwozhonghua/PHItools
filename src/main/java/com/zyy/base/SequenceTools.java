package com.zyy.base;

import com.zyy.view.ConsoleFrame;
import org.biojava.nbio.core.exceptions.CompoundNotFoundException;
import org.biojava.nbio.core.sequence.DNASequence;
import org.biojava.nbio.core.sequence.RNASequence;
import org.biojava.nbio.core.sequence.Strand;
import org.biojava.nbio.core.sequence.compound.NucleotideCompound;
import org.biojava.nbio.core.sequence.features.FeatureInterface;
import org.biojava.nbio.core.sequence.features.Qualifier;
import org.biojava.nbio.core.sequence.location.template.AbstractLocation;
import org.biojava.nbio.core.sequence.template.AbstractSequence;
import org.biojava.nbio.core.sequence.transcription.TranscriptionEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 操作生物信息序列的工具类，比如对其进行简单分析，GC含量，基因数量，正反链基因数量等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/28
 */
public class SequenceTools {
    /**
     * 私有构造方法，不允许外界创建此类实例对象
     */
    private SequenceTools() {

    }


    /**
     * 获取序列的GC含量，RNA的同样可以获取，如果是蛋白序列，则结果不准确
     *
     * @param sequence {@link AbstractSequence}
     * @return float GC含量: 0 - 1
     */
    public static float getGCContent(AbstractSequence<NucleotideCompound> sequence) {
        if (sequence == null) {
            return -1;
        }
        if (sequence instanceof DNASequence dnaSequence) {
            float GCNum = (float) (dnaSequence.getGCCount());
            int totalNum = sequence.getLength();
            if (totalNum == 0) {
                return -1;
            }
            return GCNum / totalNum;
        }
        return SequenceTools.getGCContent(sequence.getSequenceAsString());
    }

    /**
     * 根据一段字符串类型的序列获取其GC含量
     *
     * @param sequence String
     * @return float
     */
    public static float getGCContent(String sequence) {
        if (sequence == null) {
            return -1;
        }
        sequence = sequence.trim().replace(" ", "");
        char[] chars = sequence.toLowerCase().toCharArray();
        float length = chars.length;
        int GCCount = 0;
        for (char c : chars) {
            if (c == 'g' || c == 'c') {
                GCCount++;
            }
        }
        return GCCount / length;
    }

    /**
     * 获取序列的长度
     *
     * @param sequence {@link DNASequence}
     * @return int 序列长度
     */
    public static int getSeqLength(DNASequence sequence) {
        if (sequence == null) {
            return -1;
        }
        return sequence.getLength();
    }

    /**
     * 获取指定序列上所有的基因特征信息
     *
     * @param sequence {@link AbstractSequence}
     * @return List<FeatureInterface < AbstractSequence < NucleotideCompound>, NucleotideCompound>>
     */
    public static List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> getGeneFeatures(AbstractSequence<NucleotideCompound> sequence) {
        List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> geneList = new ArrayList<>();
        if (sequence == null) {
            return geneList;
        }
        List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> features = sequence.getFeatures();
        if (features == null || features.isEmpty()) {
            return geneList;
        }
        for (FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound> feature : features) {
            //情况比较复杂，需要做一些判断和处理：
            //如特征中包含了source全长信息，或者包含了gene和cds信息，实际上二者是同一段序列
            if (feature.getLocations().getLength() == sequence.getLength()) {
                //如果这段特征和序列全长一样，表示是source信息，不需要
                continue;
            }
            //其他的特征都可以保留，但如果同时有gene特征和CDS特征，则优先保留CDS特征
            //首先检查已保存的特征中是否跟当前要保存的特征位置重叠，如果重叠，表示重复，优先保留CDS等特征，把gene特征去掉
            boolean exist = false;
            for (FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound> savedFeature : geneList) {
                AbstractLocation location = feature.getLocations();
                AbstractLocation savedLocation = savedFeature.getLocations();
                if (location.getStart().getPosition().equals(savedLocation.getStart().getPosition()) &&
                        location.getEnd().getPosition().equals(savedLocation.getStart().getPosition())) {
                    //如果完全相等，表示是同一段序列
                    if (savedFeature.getType().toLowerCase().equals(GeneType.GENE.getType())) {
                        //将其替换掉
                        exist = true;
                        geneList.remove(savedFeature);
                        geneList.add(feature);
                        break;
                    }
                }
            }
            if (!exist) {
                geneList.add(feature);
            }
        }
        return geneList;
    }

    /**
     * 获取指定序列包含的所有基因数量
     *
     * @param sequence {@link DNASequence}
     * @return int 基因数量
     */
    public static int getGeneCount(DNASequence sequence) {
        return getGeneFeatures(sequence).size();
    }

    /**
     * 获取指定序列包含的正链上的基因数量
     *
     * @param sequence {@link DNASequence}
     * @return int 位于正链上的基因数量
     */
    public static int getPositiveGeneCount(DNASequence sequence) {
        List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> geneList = getGeneFeatures(sequence);
        int size = 0;
        for (FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound> feature : geneList) {
            if (feature.getLocations().getStrand() == Strand.POSITIVE) {
                size++;
            }
        }
        return size;
    }

    /**
     * 获取指定序列包含的负链上的基因数量
     *
     * @param sequence {@link DNASequence}
     * @return int 位于负链上的基因数量
     */
    public static int getNegativeGeneCount(DNASequence sequence) {
        List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> geneList = getGeneFeatures(sequence);
        int size = 0;
        for (FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound> feature : geneList) {
            if (feature.getLocations().getStrand() == Strand.NEGATIVE) {
                size++;
            }
        }
        return size;
    }

    /**
     * 该方法默认以细菌的密码子表(11)进行转录
     *
     * @param sequence AbstractSequence<NucleotideCompound>
     * @return RNA sequence
     */
    public static String getRNASequence(AbstractSequence<NucleotideCompound> sequence) {
        if (sequence instanceof RNASequence) {
            return sequence.getSequenceAsString();
        } else if (sequence instanceof DNASequence dnaSequence) {
            //否则就是DNA序列，需要进行转录
            TranscriptionEngine.Builder builder = new TranscriptionEngine.Builder();
            builder.table(11).initMet(true).trimStop(true);
            TranscriptionEngine engine = builder.build();
            return dnaSequence.getRNASequence(engine).getSequenceAsString();
        }
        return null;
    }

    /**
     * 获取RNA序列
     * @param sequence String
     * @return String
     */
    public static String getRNASequence(String sequence){
        if (!sequence.toUpperCase().contains("U")) {
            //如果不包含U，表示为DNA序列，将其转换为RNA序列
            try {
                return getRNASequence(new DNASequence(sequence));
            } catch (CompoundNotFoundException e) {
                System.err.println(sequence + ": 转换为DNASequence对象失败！");
                return null;
            }
        } else {
            return sequence;
        }
    }

    /**
     * 该方法默认以细菌的密码子表(11)进行翻译
     *
     * @param sequence AbstractSequence<NucleotideCompound>
     * @return protein sequence
     */
    public static String getProteinSequence(AbstractSequence<NucleotideCompound> sequence) {
        TranscriptionEngine.Builder builder = new TranscriptionEngine.Builder();
        builder.table(11).initMet(true).trimStop(true);
        TranscriptionEngine engine = builder.build();
        if (sequence instanceof RNASequence rnaSequence) {
            return rnaSequence.getProteinSequence(engine).getSequenceAsString();
        } else if (sequence instanceof DNASequence dnaSequence) {
            //否则就是DNA序列，需要进行转录
            return dnaSequence
                    .getRNASequence(engine)
                    .getProteinSequence(engine)
                    .getSequenceAsString();
        }
        return null;
    }

    /**
     * 从核酸序列对象中解析出所有的基因信息，便于后续的整理和分析
     *
     * @param sequence {@link AbstractSequence}
     * @return List<Gene>
     */
    public static List<Gene> getGenesBySequence(AbstractSequence<NucleotideCompound> sequence) {
        List<Gene> geneList = new ArrayList<>();
        if (sequence == null) {
            return geneList;
        }
        List<FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound>> featureList =
                SequenceTools.getGeneFeatures(sequence);
        for (FeatureInterface<AbstractSequence<NucleotideCompound>, NucleotideCompound> feature : featureList) {
            Gene gene = new Gene();
            Map<String, List<Qualifier>> qualifiermap = feature.getQualifiers();
            for (String key : qualifiermap.keySet()) {
                for (Qualifier qualifier : qualifiermap.get(key)) {
                    String name = qualifier.getName();
                    if (name.equalsIgnoreCase("gene")) {
                        gene.setName(qualifier.getValue());
                    } else if (name.toLowerCase().contains("locus_tag")) {
                        gene.setLocusTag(qualifier.getValue());
                    } else if (name.toLowerCase().contains("product")) {
                        gene.setProduct(qualifier.getValue());
                    } else if (name.toLowerCase().contains("translation")) {
                        gene.setProteinSequence(qualifier.getValue());
                    }
                }
            }
            gene.setType(GeneType.getGeneType(feature.getType()));
            gene.setStart(feature.getLocations().getStart().getPosition());
            gene.setEnd(feature.getLocations().getEnd().getPosition());
            gene.setStrain(feature.getLocations().getStrand().getStringRepresentation());
            gene.setNucleotideSequence(sequence.getSequenceAsString(
                    feature.getLocations().getStart().getPosition(),
                    feature.getLocations().getEnd().getPosition(),
                    feature.getLocations().getStrand()));
            gene.setGCContent(getGCContent(gene.getNucleotideSequence()));
            //如果氨基酸序列没有找到，则自己生成
            if (gene.getProteinSequence() == null) {
                AbstractSequence<NucleotideCompound> geneSequence = getGeneSequence(sequence, gene);
                if (geneSequence != null) {
                    gene.setProteinSequence(getProteinSequence(geneSequence));
                }
            }
            geneList.add(gene);
        }
        return geneList;
    }

    private static AbstractSequence<NucleotideCompound> getGeneSequence(AbstractSequence<NucleotideCompound> sequence, Gene gene) {
        AbstractSequence<NucleotideCompound> geneSequence = null;
        try {
            if (sequence instanceof RNASequence) {
                geneSequence = new RNASequence(gene.getNucleotideSequence());
            } else if (sequence instanceof DNASequence) {
                geneSequence = new DNASequence(gene.getNucleotideSequence());
            }
        } catch (CompoundNotFoundException e) {
            throw new RuntimeException(e);
        }
        return geneSequence;
    }
}
