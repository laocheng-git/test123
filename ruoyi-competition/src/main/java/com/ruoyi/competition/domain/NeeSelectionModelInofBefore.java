package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

import javax.validation.constraints.NotNull;

/**
 * 模型遴选数据(前）对象 nee_selection_model_inof_before
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_selection_model_inof_before")
public class NeeSelectionModelInofBefore extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 需求id
     */
    private Long demandId;
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 提交单位
     */
    private String subUnit;
    /**
     * 提交部门
     */
    private String subDept;
    /**
     * 关键词
     */
    private String keyWords;
    /**
     * 相似度
     */
    private String similarity;
    /**
     * 反馈分数
     */
    private String feedbackScore;
    /**
     * 提交时间
     */
    private Date subTime;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;
    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 技术分类  java\python\c\c++
     */
    private String techniqueClass;
    /**
     * 所属领域  H、L、K、HJJ
     */
    private String belongingField;

}
