package com.ruoyi.competition.domain.bo;

import lombok.Data;

@Data
public class EvaluationCorrectItemDetailBo {

    private Long id;
    private String nodeName;
    /**
     * 权重
     */
    private Double indicatorWeight;

    /**
     * 系统分数
     */
    private Double systemScore;

    /**
     * 人工校正分数
     */
    private Double checkScore;
}
