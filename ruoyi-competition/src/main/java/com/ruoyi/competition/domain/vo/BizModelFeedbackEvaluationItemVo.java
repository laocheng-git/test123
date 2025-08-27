package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 模型反馈评价明细视图对象 biz_model_feedback_evaluation_item
 *
 * @author ruoyi
 * @date 2025-08-27
 */
@Data
@ExcelIgnoreUnannotated
public class BizModelFeedbackEvaluationItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 体系ID
     */
    @ExcelProperty(value = "体系ID")
    private Long evaluationId;

    /**
     * 节点ID
     */
    @ExcelProperty(value = "节点ID")
    private Long nodeId;

    /**
     * 节点名称
     */
    @ExcelProperty(value = "节点名称")
    private String nodeName;

    /**
     * 节点级别
     */
    @ExcelProperty(value = "节点级别")
    private Long nodeLevel;

    /**
     * 父节点ID
     */
    @ExcelProperty(value = "父节点ID")
    private Long parentNodeId;

    /**
     * 父节点名称
     */
    @ExcelProperty(value = "父节点名称")
    private Long parentNodeName;

    /**
     * 系统分数
     */
    @ExcelProperty(value = "系统分数")
    private Double systemScore;

    /**
     * 检查分数
     */
    @ExcelProperty(value = "检查分数")
    private Double checkScore;

    /**
     * 指标体系ID
     */
    @ExcelProperty(value = "指标体系ID")
    private Long systemId;

    /**
     * 权重
     */
    private Double indicatorWeight;

    /**
     * 指标分类
     */
    private Long  indicatorClass;
}
