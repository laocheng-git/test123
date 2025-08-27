package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 模型反馈评价业务对象 biz_model_feedback_evaluation
 *
 * @author ruoyi
 * @date 2025-08-26
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizModelFeedbackEvaluationCorrectBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 分数
     */
    private Double score;

    /**
     * 质量集合
     */
    private ModelFeedbackEvaluationCorrectItemBo qualityData;
    /**
     * 贡献度
     */
    private ModelFeedbackEvaluationCorrectItemBo contributionData;

    /**
     * 逼真度
     */
    private ModelFeedbackEvaluationCorrectItemBo realismData;
}
