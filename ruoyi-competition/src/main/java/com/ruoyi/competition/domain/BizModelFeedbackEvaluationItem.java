package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 模型反馈评价明细对象 biz_model_feedback_evaluation_item
 *
 * @author ruoyi
 * @date 2025-08-27
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_model_feedback_evaluation_item")
public class BizModelFeedbackEvaluationItem extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 体系ID
     */
    private Long evaluationId;
    /**
     * 节点ID
     */
    private Long nodeId;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 节点级别
     */
    private Long nodeLevel;
    /**
     * 父节点ID
     */
    private Long parentNodeId;
    /**
     * 父节点名称
     */
    private String parentNodeName;

    /**
     * 权重
     */
    private Double indicatorWeight;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 系统分数
     */
    private Double systemScore;
    /**
     * 检查分数
     */
    private Double checkScore;
    /**
     * 指标体系ID
     */
    private Long systemId;


    private Long systemVersion;

    private Long indicatorClass;

}
