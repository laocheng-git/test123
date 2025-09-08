package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 模型遴选指标体系对象 mod_indicator_system_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("mod_indicator_system_info")
public class ModIndicatorSystemInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 指标体系名称
     */
    private String indicatorSystemName;
    /**
     * 求和方法
     */
    private String summationMethod;

    /**
     * 描述
     */
    private String remark;
    /**
     * 应用状态
     */
    private Long state;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
