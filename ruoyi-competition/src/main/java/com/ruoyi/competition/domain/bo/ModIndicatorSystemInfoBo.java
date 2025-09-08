package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import com.ruoyi.common.core.domain.BaseEntity;

import java.util.List;

/**
 * 模型遴选指标体系业务对象 mod_indicator_system_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */

@Data
public class ModIndicatorSystemInfoBo extends BaseEntity {

    /**
     * 主键id
     */
//    @NotNull(message = "主键id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 指标体系名称
     */
    @NotBlank(message = "指标体系名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String indicatorSystemName;

    /**
     * 求和方法
     */
    @NotBlank(message = "求和方法为空", groups = { AddGroup.class, EditGroup.class })
    private String summationMethod;

    /**
     * 描述
     */
//    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 应用状态
     */
//    @NotNull(message = "应用状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long state;

    /**
     * 模型遴选指标数据
     * */
    private List<ModIndicatorInfoBo> modIndicatorInfoBoList;


}
