package com.ruoyi.competition.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 模型遴选数据对象 nee_selection_model_inof
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_selection_model_inof")
public class NeeSelectionModelInof extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 模型id
     */
    private Long modelId;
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
     * 技术分类  java\python\c\c++
     */
    private String techniqueClass;
    /**
     * 所属领域  H、L、K、HJJ
     */
    private String belongingField;

}
