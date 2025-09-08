package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class ModelFeedbackEvaluationScoreVo {

    /**
     * 指标
     */
    private String targetName;

    /**
     * 权重
     */
    private Double indicatorWeight;

    /**
     * 分数
     */
    private Double systemScore;

    /**
     * 百分比
     */
    private Double percentage;

    /**
     * 人工校正分数
     */
    private Double checkScore;


    private Long id;
}
