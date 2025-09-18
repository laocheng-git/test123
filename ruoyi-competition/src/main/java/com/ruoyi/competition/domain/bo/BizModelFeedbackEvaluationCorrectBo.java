package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.competition.domain.vo.ModelScoreDetailRespVo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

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

    @NotNull(message = "分数id不能为空")
    private Long scoreId;
    /**
     * 分数
     */
    private Double score;

    private List<ModelScoreDetailRespVo.Level2_3NodeVO> node3List;
    private List<ModelScoreDetailRespVo.Level2NodeVO> node2List;
}
