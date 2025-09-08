package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.experimental.Accessors;

/**
 * 模型遴选指标对象 mod_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("mod_indicator_info")
public class ModIndicatorInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 指标体系id
     */
    private Long indicatorSystemId;
    /**
     * 指标名称
     */
    private String indicatorName;
    /**
     * 指标权重
     */
    private Long indicatorWeight;
    /**
     * 计算方法
     */
    private String calculationMethod;
    /**
     * 描述
     */
    private String remark;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
