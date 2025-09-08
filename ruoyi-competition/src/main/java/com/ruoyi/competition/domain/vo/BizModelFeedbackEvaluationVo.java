package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 模型反馈评价视图对象 biz_model_feedback_evaluation
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@ExcelIgnoreUnannotated
public class BizModelFeedbackEvaluationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 体系名称
     */
    @ExcelProperty(value = "体系名称")
    private String name;

    /**
     * 模型领域
     */
    @ExcelProperty(value = "模型领域")
    private Long modelField;

    private String modelFieldDesc;

    /**
     * 指标体系ID
     */
    private Long systemId;

    /**
     * 技术分类
     */
    @ExcelProperty(value = "技术分类")
    private Long techClass;
    private String techClassDesc;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 注册时间
     */
    @ExcelProperty(value = "注册时间")
    private Date registTime;

    /**
     * 提交人USER_ID
     */
    @ExcelProperty(value = "提交人USER_ID")
    private Long submitUserId;

    /**
     * 提交人名称
     */
    @ExcelProperty(value = "提交人名称")
    private String submitUserName;

    /**
     * 工作单位
     */
    @ExcelProperty(value = "工作单位")
    private String workPlace;

    /**
     * 联系电话
     */
    @ExcelProperty(value = "联系电话")
    private String phone;

    /**
     * 分数
     */
    @ExcelProperty(value = "分数")
    private Double score;

    /**
     * 计算明细JSON
     */
    @ExcelProperty(value = "计算明细JSON")
    private String scoreJson;

    /**
     * 部门
     */
    @ExcelProperty(value = "部门")
    private String deptName;

    /**
     * 校正分数
     */
    @ExcelProperty(value = "校正分数")
    private Double checkScore;

    /**
     * 关键词
     */
    private String keywords;

    /**
     * 模型反馈
     */
    private List<ModelFeedbackEvaluationScoreVo> modelItemList;

    /**
     * 质量
     */
    private List<ModelFeedbackEvaluationScoreVo> qualityList;

    /**
     * 贡献度
     */
    private List<ModelFeedbackEvaluationScoreVo> contributionList;

    /**
     * 逼真度
     */
    private List<ModelFeedbackEvaluationScoreVo> fidelityList;
}
