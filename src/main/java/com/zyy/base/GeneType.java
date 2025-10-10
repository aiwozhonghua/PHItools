package com.zyy.base;

import com.zyy.utils.StringUtils;

/**
 * 基因类型，gene，cds，rna，trna，mirna等
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/10/28
 */
public enum GeneType {
    GENE("gene"),
    CDS("cds"),
    tRNA("trna"),
    UNKNOWN("unknown");

    private String type = "";

    private GeneType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    /**
     * 根据字符串类型来获取基因类型
     *
     * @return GeneType
     */
    public static GeneType getGeneType(String type) {
        if (StringUtils.isEmpty(type)) {
            return UNKNOWN;
        }
        type = type.trim().toLowerCase();
        return switch (type) {
            case "gene" -> GENE;
            case "cds" -> CDS;
            case "trna" -> tRNA;
            default -> UNKNOWN;
        };
    }
}
