package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 模型遴选指标业务对象 mod_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class ModIndicatorInfoBo extends BaseEntity {

    /**
     * 主键id
     */
    @NotNull(message = "主键id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 指标体系id
     */
    @NotNull(message = "指标体系id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long indicatorSystemId;

    /**
     * 指标名称
     */
    @NotBlank(message = "指标名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String indicatorName;

    /**
     * 指标权重
     */
    @NotNull(message = "指标权重不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long indicatorWeight;

    /**
     * 计算方法
     */
//    @NotBlank(message = "计算方法不能为空", groups = { AddGroup.class, EditGroup.class })
    private String calculationMethod;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;


}
