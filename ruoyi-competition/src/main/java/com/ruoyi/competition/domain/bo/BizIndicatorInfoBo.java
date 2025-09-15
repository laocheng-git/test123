package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 指标信息业务对象 biz_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-15
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizIndicatorInfoBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 业务类型 0 反馈评价 1 开发者遴选
     */
    @NotNull(message = "业务类型 0 反馈评价 1 开发者遴选不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 节点级别
     */
    @NotNull(message = "节点级别不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeLevel;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String nodeName;

    /**
     * 父节点
     */
    @NotNull(message = "父节点不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeParent;

    /**
     * 备注
     */
    private String remark;
}
