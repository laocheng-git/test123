package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class ModelFeedbackEvaluationNodeScoreVo {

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
    private Double score;

    /**
     * 百分比
     */
    private Double percentage;

    private Long nodeId;
    private String nodeName;
    private Long parentNodeId;
    private String parentNodeName;

    private Long indicatorClass;
    private Long nodeLevel;
//    private String parentNodeName;
}
