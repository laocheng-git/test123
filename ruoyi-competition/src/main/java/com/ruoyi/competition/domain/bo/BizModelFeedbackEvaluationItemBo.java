package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 模型反馈评价明细业务对象 biz_model_feedback_evaluation_item
 *
 * @author ruoyi
 * @date 2025-08-27
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizModelFeedbackEvaluationItemBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long id;

    /**
     * 体系ID
     */
    @NotNull(message = "体系ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long evaluationId;

    /**
     * 节点ID
     */
    @NotNull(message = "节点ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeId;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String nodeName;

    /**
     * 节点级别
     */
    @NotNull(message = "节点级别不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeLevel;

    /**
     * 父节点ID
     */
    @NotNull(message = "父节点ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long parentNodeId;

    /**
     * 父节点名称
     */
    @NotNull(message = "父节点名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long parentNodeName;

    /**
     * 系统分数
     */
    @NotNull(message = "系统分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double systemScore;;

    /**
     * 检查分数
     */
    @NotNull(message = "检查分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double checkScore;

    /**
     * 指标体系ID
     */
    @NotNull(message = "指标体系ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long systemId;

    /**
     * 权重
     */
    private Double indicatorWeight;
}
