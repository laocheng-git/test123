package com.ruoyi.competition.domain.bo;

import lombok.Data;
import java.util.List;

@Data
public class ModelFeedbackEvaluationCorrectItemBo {

    /**
     * 权重
     */
    private Double indicatorWeight;
    private Long indicatorClassId;
    private String indicatorClassName;
    private Double checkScore;
    private Long id;

    private List<EvaluationCorrectItemDetailBo> detailList;

}
