package com.zyy.view.genome;

import com.zyy.base.Gene;

/**
 * 选中一个基因的事件监听器，用于在GeneTablePanel面板中选中一个基因时触发
 *
 * @author 赵远洋
 * @version 1.0
 * @date 2024/12/12 10:57
 */
public interface GeneSelectedListener {

    /**
     * 选中了一个基因对象
     * @param gene {@link Gene}
     */
    public void selectedGene(Gene gene);
}
