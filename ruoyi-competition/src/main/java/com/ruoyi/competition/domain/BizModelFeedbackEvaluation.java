package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 模型反馈评价对象 biz_model_feedback_evaluation
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_model_feedback_evaluation")
public class BizModelFeedbackEvaluation extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 体系名称
     */
    private String name;
    /**
     * 模型领域
     */
    private Long modelField;
    /**
     * 指标体系ID
     */
    private Long systemId;
    /**
     * 技术分类
     */
    private Long techClass;
    /**
     * 备注
     */
    private String remark;
    /**
     * 注册时间
     */
    private Date registTime;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 提交人USER_ID
     */
    private Long submitUserId;
    /**
     * 提交人名称
     */
    private String submitUserName;
    /**
     * 工作单位
     */
    private String workPlace;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 分数
     */
    private Double score;
    /**
     * 计算明细JSON
     */
    private String scoreJson;
    /**
     * 部门
     */
    private String deptName;
    /**
     * 校正分数
     */
    private Double checkScore;
    /**
     * 指标体系 版本
     */
    private Long systemVersion;

    /**
     * 关键词
     */
    private String keywords;

}
