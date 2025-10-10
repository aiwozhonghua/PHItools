package com.zyy.base;

/**
 * 表示一个基因
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/30
 */
public class Gene {

    //基因中包含的信息
    public static final String[] GeneInfoItems = new String[]{
            "gene.id", "gene.name", "gene.type",
            "gene.strain", "gene.start", "gene.end",
            "gene.locus_tag", "gene.GC", "gene.product",
            "gene.nucleotide", "gene.protein"};

    private String name;
    private int start;
    private int end;
    private float GCContent;
    private String strain;
    private GeneType type;
    private String locusTag;
    private String product;
    private String proteinSequence;
    private String nucleotideSequence;

    /**
     * 构造方法，创建此类实例对象
     */
    public Gene() {
    }

    //===============get and set method===============

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public String getStrain() {
        return strain;
    }

    public void setStrain(String strain) {
        this.strain = strain;
    }

    public GeneType getType() {
        return type;
    }

    public void setType(GeneType type) {
        this.type = type;
    }

    public String getLocusTag() {
        return locusTag;
    }

    public void setLocusTag(String locusTag) {
        this.locusTag = locusTag;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getProteinSequence() {
        return proteinSequence;
    }

    public void setProteinSequence(String proteinSequence) {
        this.proteinSequence = proteinSequence;
    }

    public String getNucleotideSequence() {
        return nucleotideSequence;
    }

    public void setNucleotideSequence(String nucleotideSequence) {
        this.nucleotideSequence = nucleotideSequence;
    }

    public float getGCContent() {
        return GCContent;
    }

    public void setGCContent(float GCContent) {
        this.GCContent = GCContent;
    }
}
